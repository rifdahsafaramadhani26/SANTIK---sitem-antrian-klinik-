# SANTIK — Java Swing

Source: `src/` (api, controller, model, view, realtime). Main class: `Main`.
Buka folder project di VS Code dengan Java Extension Pack, atau jalankan dari root:

```powershell
$files = Get-ChildItem .\realtime-client-tier-swing\src -Recurse -Filter *.java | ForEach-Object FullName
New-Item -ItemType Directory -Force .\realtime-client-tier-swing\bin | Out-Null
javac -encoding UTF-8 -cp "realtime-client-tier-swing/lib/*" -d realtime-client-tier-swing/bin $files
java -cp "realtime-client-tier-swing/bin;realtime-client-tier-swing/lib/*" Main
```

Aplikasi menggunakan PHP di `http://localhost/SANTIK-SISTEM-ANTRIAN-KLINIK/realtime-application-tier-php/public/` dan WebSocket localhost port 8081. Android lama disimpan di `legacy/android-app`.
