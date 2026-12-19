# Development tools for Ubuntu 24.04

## APT

See [Ubuntu's package management guide](https://ubuntu.com/os/docs/latest/how-to/software/packages/package-management/) for details.

```sh
sudo apt update
sudo apt install -y snapd
```

## curl

See [curl](https://curl.se) for details.

```sh
sudo apt install -y curl
curl --version
```

## jq

See [jq](https://github.com/jqlang/jq) for details.

```sh
sudo apt install -y jq
jq --version
```

## yq

See [yq](https://github.com/mikefarah/yq) for details.

```sh
sudo snap install yq
yq --version
```

## Git

See [Git](https://git-scm.com/book/en/v2/Getting-Started-Installing-Git) for details.

```sh
sudo apt install -y git
git --version
git config --global user.name "Your Name"
git config --global user.email "you@example.com"
git config --global pull.rebase true
```

## Mise

See [mise](https://mise.jdx.dev/installing-mise.html) for details. See [shell setup](https://mise.jdx.dev/shell-setup.html) for details.

```sh
curl -fsSL https://mise.run | sh
echo 'eval "$(~/.local/bin/mise activate bash)"' >> ~/.bashrc
source ~/.bashrc
mise --version
```

## Java

See [mise's Java tool](https://mise.jdx.dev/lang/java.html) for details.

```sh
mise use --global java@temurin-25
java --version
```

## Gradle

See [mise](https://mise.jdx.dev) for details.

```sh
mise use --global gradle@9.4.1
gradle --version
```

## Node.js

See [mise's Node.js tool](https://mise.jdx.dev/lang/node.html) for details.

```sh
mise use --global node@24
node --version
npm --version
```

## Docker

See the [Docker CLI reference](https://docs.docker.com/reference/cli/docker/) for details. Rancher Desktop provides the Docker CLI and container runtime; run these checks after installing and starting it.

```sh
docker --version
docker info
```

## Kubectl

See [the kubectl installation guide for Linux](https://kubernetes.io/docs/tasks/tools/install-kubectl-linux/) for details. Rancher Desktop supplies kubectl; run this check after installing and starting it.

```sh
kubectl version --client
```

## Helm

See [Helm](https://helm.sh/docs/intro/install/) for details. Rancher Desktop supplies Helm; run this check after installing and starting it.

```sh
helm version
```

## Flux

See [Flux](https://fluxcd.io/flux/installation/) for details.

```sh
mise use --global flux2@latest
flux --version
```

## ZeroTier

See [ZeroTier](https://www.zerotier.com/download/) for details.

```sh
curl -s https://install.zerotier.com | sudo bash
sudo zerotier-cli -v
sudo zerotier-cli join NETWORK_ID
sudo zerotier-cli status
```

Replace `NETWORK_ID` with the network ID from ZeroTier Central.

## DBeaver

See [DBeaver](https://dbeaver.io/download) for details.

```sh
sudo snap install dbeaver-ce --classic
```

## Rancher Desktop

See [Rancher Desktop's Linux installation guide](https://docs.rancherdesktop.io/getting-started/installation/) for details. Rancher Desktop requires an x86_64 processor with hardware virtualization and read/write access to `/dev/kvm`.
Launch Rancher Desktop and wait for it to finish starting before using Docker CLI, kubectl, or Helm.

```sh
rdctl version
```
