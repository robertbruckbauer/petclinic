# Development tools for Windows 11

## Windows Subsystem for Linux (WSL2)

See [Microsoft's WSL installation guide](https://learn.microsoft.com/en-us/windows/wsl/install) for details. Create a username and password when Ubuntu first starts.

```powershell
wsl --install -d Ubuntu-24.04
wsl --status
```

## Chocolatey

See [Chocolatey](https://chocolatey.org/install) for details. Run PowerShell as Administrator.

```powershell
Set-ExecutionPolicy Bypass -Scope Process -Force; [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))
```

## curl

See [curl](https://curl.se/windows/microsoft.html) for details. Run the install command in PowerShell as Administrator.

```powershell
choco install curl
curl.exe --version
```

## jq

See [jq](https://github.com/jqlang/jq) for details. Run the install command in PowerShell as Administrator.

```powershell
choco install jq
jq.exe --version
```

## yq

See [yq](https://github.com/mikefarah/yq) for details. Run the install command in PowerShell as Administrator.

```powershell
choco install yq
yq.exe --version
```

## Git

See [Git](https://git-scm.com/book/en/v2/Getting-Started-Installing-Git) for details. Run the install command in PowerShell as Administrator.

```powershell
choco install git
git --version
git config --global user.name "Your Name"
git config --global user.email "you@example.com"
git config --global pull.rebase true
```

## Mise

See [mise](https://mise.jdx.dev/installing-mise.html) for details.

```powershell
irm https://mise.run/powershell | iex
mise --version
```

Add the PowerShell activation hook to `$PROFILE`, then open a new PowerShell session:

```powershell
if (-not (Test-Path $PROFILE)) { New-Item -ItemType File -Path $PROFILE -Force | Out-Null }
Add-Content $PROFILE '(&mise activate pwsh) | Out-String | Invoke-Expression'
```

## Java

See [mise](https://mise.jdx.dev/lang/java.html) for details.

```powershell
mise use --global java@temurin-25
java.exe --version
```

## Gradle

See [mise](https://mise.jdx.dev) for details.

```powershell
mise use --global gradle@9.4.1
gradle.exe --version
```

## Node.js

See [mise](https://mise.jdx.dev/lang/node.html) for details.

```powershell
mise use --global node@24
node.exe --version
npm.cmd --version
```

## Docker

See the [Docker CLI reference](https://docs.docker.com/reference/cli/docker/) for details. Rancher Desktop below provides the Docker CLI and container runtime; run these checks after starting it.

```powershell
docker.exe --version
docker.exe info
```

## Kubectl

See [the kubectl installation guide for Windows](https://kubernetes.io/docs/tasks/tools/install-kubectl-windows) for details. Run the install command in PowerShell as Administrator.

```powershell
choco install kubernetes-cli
kubectl.exe version
```

## Helm

See [Helm](https://helm.sh/docs/intro/install) for details. Run the install command in PowerShell as Administrator.

```powershell
choco install kubernetes-helm
helm.exe version
```

## Flux

See [Flux](https://fluxcd.io/flux/installation/) for details. Run the install command in PowerShell as Administrator.

```powershell
choco install flux
flux --version
```

## ZeroTier

See [ZeroTier](https://www.zerotier.com/download) for details. Run the install and join commands in PowerShell as Administrator.

```powershell
choco install zerotier-one
zerotier-cli -v
zerotier-cli join NETWORK_ID
zerotier-cli status
```

Replace `NETWORK_ID` with the network ID from ZeroTier Central.

## DBeaver

See [DBeaver](https://dbeaver.io/download) for details. Run the install command in PowerShell as Administrator.

```powershell
choco install dbeaver
```

## Rancher Desktop

See [Rancher Desktop](https://rancherdesktop.io) for details. Run the install command in PowerShell as Administrator, then start the app before using Docker CLI.

```powershell
choco install rancher-desktop
```
