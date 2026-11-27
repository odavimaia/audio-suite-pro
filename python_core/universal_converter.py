"""
Audio Suite Pro - Universal Audio Normalizer and Converter Core
Multithreaded audio processing engine utilizing FFmpeg for EBU R128 loudness normalization.
"""

import os
import sys
import shutil
import subprocess
import platform
import unicodedata
import time
import concurrent.futures
import io

if sys.platform.startswith('win'):
    try:
        sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
        sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')
    except Exception:
        pass

TARGET_EXT = ".mp3"
SOURCE_EXTS = ('.m4a', '.m4b', '.ogg', '.opus', '.flac', '.wav', '.wma', '.aac', '.mp3', '.mp4', '.webm')

BITRATE = "320k"
SAMPLE_RATE = "44100"
LOUDNESS_TARGET = "-14" # LUFS
TRUE_PEAK = "-1"        # dBTP

USER_MUSIC_DIR = os.path.join(os.path.expanduser("~"), "Music")
DEFAULT_TARGET_FOLDER = os.path.join(USER_MUSIC_DIR, "AudioSuitePro")

def check_dependencies():
    script_dir = os.path.dirname(os.path.abspath(__file__))
    if script_dir not in os.environ.get("PATH", ""):
        os.environ["PATH"] = script_dir + os.path.pathsep + os.environ.get("PATH", "")

    if shutil.which("ffmpeg"):
        return True
    print("⚠️ FFmpeg não foi encontrado no sistema.")
    sys.exit(1)

def sanitize_filename(filename):
    nfkd_form = unicodedata.normalize('NFKD', filename)
    filename = "".join([c for c in nfkd_form if not unicodedata.combining(c)])
    safe_name = filename.replace(" ", "_").replace("&", "e").replace("+", "_")
    return "".join([c for c in safe_name if c.isalnum() or c in ('_', '-')])

def process_file_task(task_args):
    input_path, target_fmt, loudness_val = task_args
    root = os.path.dirname(input_path)
    filename = os.path.basename(input_path)

    if filename.startswith(".temp_"):
        return None

    name_no_ext = os.path.splitext(filename)[0]
    target_ext = f".{target_fmt.lower().strip('.')}"
    safe_name = sanitize_filename(name_no_ext) + target_ext
    output_path = os.path.join(root, safe_name)
    temp_path = os.path.join(root, f".temp_{safe_name}")

    try:
        audio_filter = f"loudnorm=I={loudness_val}:TP={TRUE_PEAK}:LRA=11:linear=true"

        command = ['ffmpeg', '-i', input_path]

        if target_ext == '.mp3':
            command.extend(['-vn', '-ar', SAMPLE_RATE, '-ac', '2', '-b:a', BITRATE, '-id3v2_version', '3'])
        elif target_ext == '.flac':
            command.extend(['-vn', '-ar', SAMPLE_RATE, '-ac', '2', '-c:a', 'flac'])
        elif target_ext == '.m4a':
            command.extend(['-vn', '-ar', SAMPLE_RATE, '-ac', '2', '-c:a', 'aac', '-b:a', '256k'])
        elif target_ext == '.wav':
            command.extend(['-vn', '-ar', SAMPLE_RATE, '-ac', '2', '-c:a', 'pcm_s16le'])
        else:
            command.extend(['-vn', '-ar', SAMPLE_RATE, '-ac', '2', '-b:a', BITRATE])

        command.extend([
            '-af', audio_filter,
            '-map_metadata', '0',
            '-y', '-hide_banner', '-loglevel', 'error',
            temp_path
        ])

        subprocess.run(command, check=True)

        if os.path.exists(temp_path) and os.path.getsize(temp_path) > 10000:
            if os.path.exists(input_path):
                os.remove(input_path)
            if os.path.exists(output_path) and output_path != input_path:
                if os.path.exists(output_path):
                    os.remove(output_path)
            os.rename(temp_path, output_path)

            return f"✅ Normalizado ({target_fmt.upper()} {loudness_val}LUFS): {safe_name}"
        else:
            if os.path.exists(temp_path):
                os.remove(temp_path)
            return f"⚠️ Falha de integridade: {filename}"

    except Exception as e:
        if os.path.exists(temp_path):
            os.remove(temp_path)
        return f"❌ Erro em {filename}: {str(e)}"

def main():
    if not check_dependencies():
        return

    target_path = DEFAULT_TARGET_FOLDER
    target_fmt = "mp3"
    loudness_val = LOUDNESS_TARGET

    if len(sys.argv) > 1 and sys.argv[1].strip():
        target_path = sys.argv[1]
    if len(sys.argv) > 2 and sys.argv[2].strip():
        target_fmt = sys.argv[2]
    if len(sys.argv) > 3 and sys.argv[3].strip():
        loudness_val = sys.argv[3]

    print(f"🚀 Audio Suite Pro - Normalizer Engine")
    print(f"📂 Alvo: {target_path}")
    print(f"🎛️ Formato: {target_fmt.upper()} | Loudness Target: {loudness_val} LUFS")
    print("---------------------------------------------------")

    tasks = []

    if os.path.isfile(target_path):
        if target_path.lower().endswith(SOURCE_EXTS):
            tasks.append((target_path, target_fmt, loudness_val))
        else:
            print("❌ Formato não suportado.")
            return
    elif os.path.isdir(target_path):
        for root, dirs, files in os.walk(target_path):
            for file in files:
                if file.lower().endswith(SOURCE_EXTS) and not file.startswith(".temp_"):
                    tasks.append((os.path.join(root, file), target_fmt, loudness_val))
    else:
        print("❌ Caminho inválido.")
        return

    total = len(tasks)
    if total == 0:
        print("Nenhum arquivo de áudio encontrado.")
        return

    print(f"🎯 {total} arquivos na fila. Iniciando...")

    total_cores = os.cpu_count() or 4
    if total_cores <= 4:
        workers_limit = 2
    else:
        calc_limit = total_cores // 2
        workers_limit = calc_limit if calc_limit >= 2 else 2

    processed_count = 0
    with concurrent.futures.ThreadPoolExecutor(max_workers=workers_limit) as executor:
        for result in executor.map(process_file_task, tasks):
            if result:
                processed_count += 1
                print(f"[{processed_count}/{total}] {result}")

    print("---------------------------------------------------")
    print("✅ [1/1] Conversão Finalizada")

if __name__ == "__main__":
    main()
