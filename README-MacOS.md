# Development tools for macOS

## Homebrew

See [Homebrew](https://brew.sh) for details.

```sh
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
brew --version
```

## curl

See [curl](https://curl.se) for details.

```sh
curl --version
```

## jq

See [jq](https://github.com/jqlang/jq) for details.

```sh
brew install jq
jq --version
```

## yq

See [yq](https://github.com/mikefarah/yq) for details.

```sh
brew install yq
yq --version
```

## Git

See [Git](https://git-scm.com/book/en/v2/Getting-Started-Installing-Git) for details.

```sh
brew install git
git --version
git config --global user.name "Your Name"
git config --global user.email "you@example.com"
git config --global pull.rebase true
```

## Mise

See [mise](https://mise.jdx.dev/installing-mise.html) for details. See [shell setup](https://mise.jdx.dev/shell-setup.html) for details.

```sh
brew install mise
echo 'eval "$(mise activate zsh)"' >> "${ZDOTDIR:-$HOME}/.zshrc"
source "${ZDOTDIR:-$HOME}/.zshrc"
mise --version
```

## Java

See [mise](https://mise.jdx.dev/lang/java.html) for details.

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

See [mise](https://mise.jdx.dev/lang/node.html) for details.

```sh
mise use --global node@24
node --version
npm --version
```

## Docker

See the [Docker CLI reference](https://docs.docker.com/reference/cli/docker/) for details. Rancher Desktop below provides the Docker CLI and container runtime; run these checks after starting it.

```sh
docker --version
docker info
```

## Kubectl

See [the kubectl installation guide for macOS](https://kubernetes.io/docs/tasks/tools/install-kubectl-macos) for details.

```sh
brew install kubectl
kubectl version
```

## Helm

See [Helm](https://helm.sh/docs/intro/install) for details.

```sh
brew install helm
helm version
```

## Flux

See [Flux](https://fluxcd.io/flux/installation/) for details.

```sh
brew install fluxcd/tap/flux
flux --version
```

## ZeroTier

See [ZeroTier](https://www.zerotier.com/download) for details.

```sh
brew install --cask zerotier-one
zerotier-cli -v
```

## DBeaver

See [DBeaver](https://dbeaver.io/download) for details.

```sh
brew install --cask dbeaver-community
```

## Rancher Desktop

See [Rancher Desktop](https://rancherdesktop.io) for details. Start the app before using Docker CLI.

```sh
brew install --cask rancher
rdctl version
docker info
```
