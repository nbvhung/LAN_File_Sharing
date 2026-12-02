# Mã hóa tham số sang ASCII khi gọi Java từ PowerShell để giữ nguyên đường dẫn và tên file có dấu.
function Invoke-LanJava {
    param([string] $ClassPath, [string] $MainClass, [string[]] $ApplicationArguments)
    $encoded = foreach ($argument in $ApplicationArguments) {
        [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($argument))
    }
    & java -cp $ClassPath $MainClass '--base64-args' @encoded
    $script:LanJavaExitCode = $LASTEXITCODE
}
