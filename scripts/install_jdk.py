from pathlib import Path
import urllib.request
import zipfile

home = Path.home()
tools = home / 'tools'
tools.mkdir(exist_ok=True)
zip_path = tools / 'OpenJDK17U-jdk_x64_windows_hotspot_17.0.19_10.zip'
url = 'https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.19+10/OpenJDK17U-jdk_x64_windows_hotspot_17.0.19_10.zip'
if not zip_path.exists():
    print('Downloading JDK...')
    urllib.request.urlretrieve(url, zip_path)
else:
    print('JDK zip already exists')
with zipfile.ZipFile(zip_path, 'r') as z:
    z.extractall(tools)
extracts = [p for p in tools.iterdir() if p.is_dir() and p.name.startswith('jdk-17')]
print('Extracted dirs:')
for p in extracts:
    print(' -', p)
