$lines = Get-Content "specs\Bayanihan App - Design System & Screens.html" -Encoding UTF8

$startIdx = -1
$endIdx = -1
for ($i = 0; $i -lt $lines.Count; $i++) {
    if ($lines[$i] -match "<!-- SCREEN 6: FOOD LISTING DETAILS") {
        $startIdx = $i
    }
    if ($startIdx -ne -1 -and $lines[$i] -match '<div style="text-align:center;margin-top:60px;') {
        $endIdx = $i - 1
        break
    }
}

if ($startIdx -ne -1 -and $endIdx -ne -1) {
    $block = $lines[$startIdx..$endIdx]
    $lines = $lines[0..($startIdx-1)] + $lines[($endIdx+1)..($lines.Count-1)]
    
    $insertIdx = -1
    for ($i = 0; $i -lt $lines.Count; $i++) {
        if ($lines[$i] -match "<!-- /consumer screens grid -->") {
            $insertIdx = $i
            break
        }
    }
    
    if ($insertIdx -ne -1) {
        $lines = $lines[0..($insertIdx-1)] + $block + $lines[$insertIdx..($lines.Count-1)]
        $lines | Set-Content "specs\Bayanihan App - Design System & Screens.html" -Encoding UTF8
        Write-Output "Successfully moved SCREEN 6"
    } else {
        Write-Output "Could not find insert point"
    }
} else {
    Write-Output "Could not find SCREEN 6 block"
}
