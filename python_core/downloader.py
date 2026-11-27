"""
Audio Suite Pro - Downloader Module
Orchestrates media downloading, metadata extraction, and thumbnail embedding using yt-dlp.
"""

import os
import sys
import subprocess
import shutil
import io

if sys.platform.startswith('win'):
    try:
        sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
        sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')
    except Exception:
        pass

USER_MUSIC_DIR = os.path.join(os.path.expanduser("~"), "Music")
OUTPUT_FOLDER = os.path.join(USER_MUSIC_DIR, "AudioSuitePro")

def ensure_ffmpeg_in_path():
    script_dir = os.path.dirname(os.path.abspath(__file__))
    if script_dir not in os.environ.get("PATH", ""):
        os.environ["PATH"] = script_dir + os.path.pathsep + os.environ.get("PATH", "")

    if shutil.which("ffmpeg") is None:
        print("❌ ERRO FATAL: FFmpeg não foi encontrado no sistema.", flush=True)
        sys.exit(1)

def download_media(query, is_direct_url=True, audio_format="mp3"):
    if "list=" in query:
        try:
            playlist_id = query.split("list=")[1].split("&")[0]
            if playlist_id:
                query = f"https://www.youtube.com/playlist?list={playlist_id}"
        except Exception:
            pass
    elif "music.youtube.com" in query:
        query = query.replace("music.youtube.com", "www.youtube.com")

    target = query if is_direct_url else f"ytsearch1:{query}"
    os.makedirs(OUTPUT_FOLDER, exist_ok=True)

    fmt = audio_format.lower().strip()
    if fmt not in ['mp3', 'flac', 'm4a', 'wav']:
        fmt = 'mp3'

    progress_template = "[download] [%(info.playlist_index|1)s/%(info.n_entries|1)s] %(progress._percent_str)s"

    command = [
        sys.executable, '-m', 'yt_dlp',
        target,
        '-x',
        '--audio-format', fmt,
        '--audio-quality', '0',
        '--embed-thumbnail',
        '--add-metadata',
        '--convert-thumbnails', 'jpg',
        '-P', OUTPUT_FOLDER,
        '--newline',
        '--progress',
        '--no-warnings',
        '--ignore-errors',
        '--progress-template', progress_template
    ]

    if is_direct_url and ("list=" in query or "playlist" in query.lower()):
        album_template = '%(playlist,album,playlist_title|Álbum Desconhecido)s/%(playlist_index)02d - %(title)s.%(ext)s'
        command.extend(['--yes-playlist', '-o', album_template])
    else:
        single_template = '%(title)s.%(ext)s'
        command.extend(['--no-playlist', '-o', single_template])

    has_downloaded = False
    downloaded_files = []

    try:
        process = subprocess.Popen(
            command,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,
            encoding='utf-8',
            errors='replace',
            bufsize=1
        )

        for line in process.stdout:
            print(line, end='', flush=True)
            if "%" in line or "[download] Destination:" in line:
                has_downloaded = True

            if "Destination:" in line:
                dest_path = line.split("Destination:", 1)[1].strip()
                downloaded_files.append(dest_path)
            elif "has already been downloaded" in line:
                already_path = line.replace("[download]", "").replace("has already been downloaded", "").strip()
                downloaded_files.append(already_path)

        process.wait()

        target_path = OUTPUT_FOLDER
        if downloaded_files:
            parents = [os.path.dirname(f) for f in downloaded_files if os.path.exists(f) or os.path.exists(os.path.dirname(f))]
            if parents:
                sub_parents = [p for p in parents if p != OUTPUT_FOLDER and p.startswith(OUTPUT_FOLDER)]
                if sub_parents:
                    target_path = sub_parents[0]
                elif len(parents) == 1 and os.path.isfile(downloaded_files[0]):
                    target_path = downloaded_files[0]

        print(f"[TARGET_PATH] {target_path}", flush=True)
        return has_downloaded
    except Exception as e:
        print(f"⚠️ Erro no processamento de mídia: {e}", flush=True)
        return False

def main():
    ensure_ffmpeg_in_path()
    url = sys.argv[1] if len(sys.argv) > 1 else None
    fmt = sys.argv[2] if len(sys.argv) > 2 else "mp3"

    if url:
        success = download_media(url, is_direct_url=True, audio_format=fmt)
        if success:
            print("✅ Downloads finalizados.", flush=True)
        else:
            print("❌ ERRO: Nenhum arquivo foi baixado. Verifique a URL fornecida.", flush=True)
            sys.exit(1)
    else:
        print("🎵 Audio Suite Pro - Downloader Core", flush=True)
        url = input("URL da Mídia: ").strip()
        if url:
            success = download_media(url, is_direct_url=True, audio_format=fmt)
            if success:
                print("✅ Downloads finalizados.", flush=True)
            else:
                print("❌ ERRO: Nenhum arquivo foi baixado.", flush=True)

if __name__ == "__main__":
    main()
