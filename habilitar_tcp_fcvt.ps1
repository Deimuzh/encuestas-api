$ErrorActionPreference = 'Stop'

$tcp = 'HKLM:\SOFTWARE\Microsoft\Microsoft SQL Server\MSSQL17.FCVT\MSSQLServer\SuperSocketNetLib\Tcp'
Set-ItemProperty -Path $tcp -Name Enabled -Value 1
Set-ItemProperty -Path "$tcp\IPAll" -Name TcpDynamicPorts -Value ''
Set-ItemProperty -Path "$tcp\IPAll" -Name TcpPort -Value '1433'

Restart-Service -Name 'MSSQL$FCVT' -Force
Start-Sleep -Seconds 8
New-NetFirewallRule -DisplayName 'SQL Server FCVT TCP 1433' -Direction Inbound -Protocol TCP -LocalPort 1433 -Action Allow -ErrorAction SilentlyContinue

Write-Host 'TCP/IP habilitado para FCVT en el puerto 1433.'
Test-NetConnection -ComputerName localhost -Port 1433
