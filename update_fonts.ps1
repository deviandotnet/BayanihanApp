$lines = Get-Content "specs\Bayanihan App - Design System & Screens.html" -Encoding UTF8
for ($i=1593; $i -lt $lines.Count; $i++) {
    if ($lines[$i] -match "<!-- /consumer screens grid -->") { break }
    
    $lines[$i] = $lines[$i] -replace 'font-size:24px', 'FS_20px'
    $lines[$i] = $lines[$i] -replace 'font-size:20px', 'FS_16px'
    $lines[$i] = $lines[$i] -replace 'font-size:16px', 'FS_14px'
    $lines[$i] = $lines[$i] -replace 'font-size:14px', 'FS_12px'
    $lines[$i] = $lines[$i] -replace 'font-size:12px', 'FS_10px'
    $lines[$i] = $lines[$i] -replace 'font-size:10px', 'FS_9px'
    $lines[$i] = $lines[$i] -replace 'font-size:9px', 'FS_8px'
    
    $lines[$i] = $lines[$i] -replace 'FS_', 'font-size:'
}
$lines | Set-Content "specs\Bayanihan App - Design System & Screens.html" -Encoding UTF8
Write-Output "Fonts updated successfully"
