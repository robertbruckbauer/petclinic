#!/usr/bin/env bash
# Builds a delivery image with Jib into the local Docker daemon and pushes it to the registry.

build_and_push() {
  : "${GRADLE_PROJECT:?GRADLE_PROJECT is required}"
  : "${IMAGE:?IMAGE is required}"
  : "${REPO_ROOT:?REPO_ROOT is required}"

  local image_ref="${IMAGE%:*}"
  local image_tag="${IMAGE##*:}"
  if [[ "${image_ref}" == "${IMAGE}" ]]; then
    image_tag="latest"
  fi

  echo "Building ${GRADLE_PROJECT} as ${image_ref}:${image_tag} ..."
  (
    cd "${REPO_ROOT}"
    SERVER_IMAGE="${image_ref}" SERVER_TAG="${image_tag}" \
      ./gradlew "${GRADLE_PROJECT}:jibDockerBuild" --no-daemon
  )
  echo "Pushing ${IMAGE} ..."
  docker push "${IMAGE}"
}
