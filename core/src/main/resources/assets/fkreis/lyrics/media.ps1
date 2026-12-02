# ULGU Lyrics - liest den aktuell laufenden Song aus der Windows-Mediensteuerung
# Spotify wird immer bevorzugt; laeuft Spotify nicht, wird der aktuelle Player genommen (z. B. YouTube).
# Gibt etwa jede 0,5 Sekunden eine JSON-Zeile aus. Liest nur, steuert nichts.
$ErrorActionPreference = 'SilentlyContinue'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Add-Type -AssemblyName System.Runtime.WindowsRuntime
$asTaskGeneric = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
  $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1'
})[0]

function Await($op, [Type]$type) {
  $task = $asTaskGeneric.MakeGenericMethod($type).Invoke($null, @($op))
  $null = $task.Wait(3000)
  return $task.Result
}

$null = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType = WindowsRuntime]
$mgrType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]
$propType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties]
$mgr = Await ($mgrType::RequestAsync()) $mgrType

if ($null -eq $mgr) {
  [Console]::Out.WriteLine('{"err":"no-manager"}')
  [Console]::Out.Flush()
  exit 1
}

$lastKey = ''
$props = $null
while ($true) {
  # Spotify immer bevorzugen; nur wenn Spotify nicht laeuft, den aktuellen Player nehmen
  $s = $null
  foreach ($cand in $mgr.GetSessions()) {
    if ($cand.SourceAppUserModelId -like '*Spotify*') { $s = $cand; break }
  }
  if ($null -eq $s) { $s = $mgr.GetCurrentSession() }
  if ($null -ne $s) {
    $tl = $s.GetTimelineProperties()
    $pb = $s.GetPlaybackInfo()
    # Titel/Kuenstler nur neu holen, wenn sich etwas geaendert haben koennte (spart Leistung)
    $key = $s.SourceAppUserModelId + '|' + $tl.EndTime.Ticks
    if ($key -ne $lastKey -or $null -eq $props -or (Get-Random -Maximum 6) -eq 0) {
      $props = Await ($s.TryGetMediaPropertiesAsync()) $propType
      $lastKey = $key
    }
    $o = [ordered]@{
      t   = [string]$props.Title
      a   = [string]$props.Artist
      al  = [string]$props.AlbumTitle
      pos = [long]$tl.Position.TotalMilliseconds
      end = [long]$tl.EndTime.TotalMilliseconds
      upd = [long]$tl.LastUpdatedTime.ToUnixTimeMilliseconds()
      st  = [int]$pb.PlaybackStatus
      app = [string]$s.SourceAppUserModelId
    }
    [Console]::Out.WriteLine(($o | ConvertTo-Json -Compress))
  } else {
    [Console]::Out.WriteLine('{}')
  }
  [Console]::Out.Flush()
  Start-Sleep -Milliseconds 500
}
