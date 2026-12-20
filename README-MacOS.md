# Development tools for macOS

## homebrew

See [homebrew](https://brew.sh) for details.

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

## git

See [git](https://git-scm.com/book/en/v2/Getting-Started-Installing-Git) for details.

```sh
brew install git
git --version
git config --global user.name "Your Name"
git config --global user.email "you@example.com"
git config --global pull.rebase true
```

## mise

See [mise](https://mise.jdx.dev/installing-mise.html) for details. See [shell setup](https://mise.jdx.dev/shell-setup.html) for details.

```sh
brew install mise
echo 'eval "$(mise activate zsh)"' >> "${ZDOTDIR:-$HOME}/.zshrc"
source "${ZDOTDIR:-$HOME}/.zshrc"
mise --version
```

## java

See [java](https://mise.jdx.dev/lang/java.html) for details.

```sh
mise use --global java@temurin-25
java --version
```

## gradle

See [java](https://mise.jdx.dev/lang/java.html) for details.

```sh
mise use --global gradle@9.4.1
gradle --version
```

## node

See [node](https://mise.jdx.dev/lang/node.html) for details.

```sh
mise use --global node@24
node --version
npm --version
```

## zerotier

See [zerotier](https://www.zerotier.com/download) for details.

```sh
brew install --cask zerotier-one
zerotier-cli -v
```

## dbeaver

See [dbeaver](https://dbeaver.io/download) for details.

```sh
brew install --cask dbeaver-community
```

## rancher-desktop

See [rancher-desktop](https://rancherdesktop.io) for details. It provides the Docker CLI, kubectl, and Helm; start the app before using them.

```sh
brew install --cask rancher
rdctl version
```

## docker

See [docker](https://docs.docker.com/reference/cli/docker/) for details. Rancher Desktop provides the Docker CLI and container runtime; run these checks after starting it.

```sh
docker --version
docker info
```

## kubectl

See [kubectl](https://kubernetes.io/docs/tasks/tools/install-kubectl-macos) for details. Rancher Desktop provides kubectl; verify it after starting the app.

```sh
kubectl version
```

## helm

See [helm](https://helm.sh/docs/intro/install) for details. Rancher Desktop provides Helm; verify it after starting the app.

```sh
helm version
```

## flux

See [flux](https://fluxcd.io/flux/installation/) for details.

```sh
brew install fluxcd/tap/flux
flux --version
```
