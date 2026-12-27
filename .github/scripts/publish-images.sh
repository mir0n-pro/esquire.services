#!/usr/bin/env bash
# ===========================================================================
# Esquire services -- publish the framework images to GHCR, for a domain to build on.
# Called by .github/workflows/publish.yml on a GitHub-HOSTED Linux runner. The same images
# and tags as ghcr-publish.bat (the by-hand fallback on the dev box).
#
#   native  ghcr.io/mir0n-pro/esquire.<svc>-mock     the service with the mock; a domain adds its jar on top
#   infra   ghcr.io/mir0n-pro/esquire-<infra>        used by a domain as it is
#   keycloak also as <tag>-docker: the docker build (BASE 26.6.0, as in compose.yaml)
#
# Two tags each, from the top entry of doc/release_notes.txt: the version (v2.0.6) and the
# entry's stamp (v2.0.6-YYMM.DDHH). Multi-arch (linux/amd64, linux/arm64): OKE runs on arm64.
# Each image carries the source label, so GHCR lists it under esquire.services.
#
# Pre (done by the workflow):
#   - QEMU + docker buildx set up, `docker login ghcr.io` done
#   - the repos checked out as SIBLINGS in the runner workspace:
#       <ws>/services2  (this repo)
#       <ws>/db.seed2   (the postgres image's build input)
# ===========================================================================
set -euo pipefail

REG="ghcr.io/mir0n-pro"
PLATFORMS="linux/amd64,linux/arm64"
KC_DOCKER="quay.io/keycloak/keycloak:26.6.0"
SOURCE="org.opencontainers.image.source=https://github.com/mir0n-pro/esquire.services"
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
S2="$(cd "${HERE}/../.." && pwd)"
WS="$(cd "${S2}/.." && pwd)"

STAMP="$(grep -m1 -E '^v[0-9]' "${S2}/doc/release_notes.txt" | awk '{print $1}')"
VERSION="${STAMP%%-*}"
if [ -z "${STAMP}" ] || [ -z "${VERSION}" ]; then
  echo "ERROR: could not read the top entry of doc/release_notes.txt"
  exit 1
fi
echo "=== publish: tags ${VERSION}, ${STAMP}  platforms ${PLATFORMS} ==="

#xxx: clean, not just package -- an image takes target/*.jar as it finds it
echo "=== mvn clean package (the native modules) ==="
mvn -B -ntp -f "${S2}/pom.xml" clean package -DskipTests \
  -pl gateway,bizTree,enyMan,keySmith,kcMaster,auKeep,mesnie,gateWard -am

bx() {  # image  context  dockerfile  tag-suffix ("" for none)  [extra build args...]
  local image="$1" context="$2" dockerfile="$3" suffix="$4"
  shift 4
  echo "--- ${REG}/${image}:${VERSION}${suffix}"
  docker buildx build --platform "${PLATFORMS}" --label "${SOURCE}" "$@" \
    -t "${REG}/${image}:${VERSION}${suffix}" -t "${REG}/${image}:${STAMP}${suffix}" --push \
    -f "${dockerfile}" "${context}"
}

for pair in gateway:gateway biztree:bizTree enyman:enyMan keysmith:keySmith kcmaster:kcMaster \
            aukeep:auKeep mesnie:mesnie gateward:gateWard; do
  svc="${pair%%:*}"
  dir="${pair##*:}"
  bx "esquire.${svc}-mock" "${S2}/${dir}" "${S2}/${dir}/Dockerfile" ""
done

# postgres: the context is the workspace root, the Dockerfile copies db.seed2 and services2/postgres/initdb.
bx esquire-postgres "${WS}"               "${S2}/postgres/Dockerfile"           ""
bx esquire-activemq "${S2}/activemq"      "${S2}/activemq/Dockerfile"           ""
bx esquire-keycloak "${S2}/keycloak"      "${S2}/keycloak/Dockerfile.keycloak"  ""
bx esquire-keycloak "${S2}/keycloak"      "${S2}/keycloak/Dockerfile.keycloak"  "-docker" --build-arg "BASE=${KC_DOCKER}"

echo "=== done: ${VERSION} and ${STAMP} on ${REG} ==="
