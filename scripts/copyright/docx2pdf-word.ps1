# docx2pdf-word.ps1 - 用 Microsoft Word COM 把软著源程序清单 docx 导出为 PDF
# 用法: powershell -NoProfile -ExecutionPolicy Bypass -File docx2pdf-word.ps1 [docx路径]
# 要点：
#   1) 先导出 .tmp.pdf，成功后再替换目标 PDF，失败不丢旧文件；
#   2) 全过程写日志到 %TEMP%\docx2pdf-word.log；
#   3) 先刷新域（PAGE / NUMPAGES），再导出，保证页脚「共 N 页」正确。
param(
    [string]$Docx = (Join-Path (Split-Path -Parent (Split-Path -Parent $PSScriptRoot)) '软著材料\源程序清单-无人车智能调度平台V1.0.docx')
)

$ErrorActionPreference = 'Stop'
$log = Join-Path $env:TEMP 'docx2pdf-word.log'
function Log([string]$m) {
    $line = "{0}`t{1}" -f (Get-Date -Format 'HH:mm:ss'), $m
    Add-Content -Path $log -Value $line -Encoding UTF8
    Write-Output $line
}

if (Test-Path $log) { Remove-Item $log -Force }
if (-not (Test-Path $Docx)) { Log "FAIL`tdocx 不存在: $Docx"; exit 2 }

$pdf = [System.IO.Path]::ChangeExtension($Docx, '.pdf')
$tmp = [System.IO.Path]::ChangeExtension($Docx, '.tmp.pdf')
if (Test-Path $tmp) { Remove-Item $tmp -Force }

$app = $null
for ($i = 1; $i -le 3; $i++) {
    try {
        $app = New-Object -ComObject Word.Application
        $app.Visible = $false
        $app.DisplayAlerts = 0
        Log ("INFO`tWord COM 就绪（第 {0} 次尝试）" -f $i)
        break
    } catch {
        Log ("WARN`tWord COM 启动失败（第 {0} 次）: {1}" -f $i, $_.Exception.Message)
        Start-Sleep -Seconds 3
    }
}
if ($null -eq $app) { Log 'FAIL`tWord COM 三次均无法启动'; exit 3 }

$doc = $null
try {
    $doc = $app.Documents.Open($Docx, $false, $true)
    $doc.Fields.Update() | Out-Null
    $pages = $doc.ComputeStatistics(2)
    $doc.ExportAsFixedFormat($tmp, 17)
    $doc.Close(0)
    $doc = $null
    if (Test-Path $tmp) {
        Move-Item $tmp $pdf -Force
        $fi = Get-Item $pdf
        Log ("OK`t{0}`t{1} bytes`t{2} 页" -f $fi.Name, $fi.Length, $pages)
    } else {
        Log 'FAIL`t未生成临时 PDF'
    }
} catch {
    Log ("FAIL`t{0}`t{1}" -f $Docx, $_.Exception.Message)
    if ($null -ne $doc) { try { $doc.Close(0) } catch {} }
    if (Test-Path $tmp) { Remove-Item $tmp -Force }
}

try { $app.Quit() } catch {}
try {
    [System.Runtime.InteropServices.Marshal]::ReleaseComObject($app) | Out-Null
    [GC]::Collect()
} catch {}
Log 'DONE'
