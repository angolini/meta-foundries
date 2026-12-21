DESCRIPTION = "A CLI utility to manage compose apps"
HOMEPAGE = "https://github.com/foundriesio/composeapp"
SECTION = "devel"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://src/${GO_IMPORT}/LICENSE;md5=504a5c2455c8bb2fc5b7667833ab1a68"

GO_IMPORT = "github.com/foundriesio/composeapp"
GO_IMPORT_PROTO ?= "https"

PV = "97+git"
BRANCH ?= "main"
SRCREV = "b47b2841ebd7547c5dc9ba87bd7601b256db8400"

SRC_URI = "git://${GO_IMPORT};protocol=${GO_IMPORT_PROTO};branch=${BRANCH};destsuffix=${GO_SRCURI_DESTSUFFIX}"

inherit go-mod go-mod-update-modules

require ${BPN}-go-mods.inc
require ${BPN}-licenses.inc

RDEPENDS:${PN}-dev = "make"
GO_INSTALL = "${GO_IMPORT}/cmd/composectl"

COMPOSE_APP_STORE_ROOT ?= "/var/sota/reset-apps"
COMPOSE_APP_COMPOSE_ROOT ?= "/var/sota/compose-apps"
COMPOSE_APP_STORE_ROOT[doc] = "Directory composectl compiles in as its blob store for fetched Apps, where aktualizr-lite expects the reset-apps content. Defaults to /var/sota/reset-apps, under the storage directory the aktualizr-lite tmpfiles entry creates. A distro moving the sota storage sets this to match."
COMPOSE_APP_COMPOSE_ROOT[doc] = "Directory composectl compiles in as the location it writes App compose projects to, where aktualizr-lite expects to find them. Defaults to /var/sota/compose-apps, under the storage directory the aktualizr-lite tmpfiles entry creates. A distro moving the sota storage sets this to match."

GO_EXTRA_LDFLAGS = "\
    -X '${GO_IMPORT}/cmd/composectl/cmd.storeRoot=${COMPOSE_APP_STORE_ROOT}' \
    -X '${GO_IMPORT}/cmd/composectl/cmd.composeRoot=${COMPOSE_APP_COMPOSE_ROOT}' \
    -X '${GO_IMPORT}/cmd/composectl/cmd.Version=v${PV}' \
    -X '${GO_IMPORT}/cmd/composectl/cmd.Commit=${SRCREV}' \
"

do_install:append() {
    cd ${D}${bindir}
    ln -sf composectl aklite-apps
}

PACKAGES =+ "${PN}-aklite-apps"

FILES:${PN} = "${bindir}/composectl"
FILES:${PN}-aklite-apps = "${bindir}/aklite-apps"

RDEPENDS:${PN}-aklite-apps = "${PN}"
