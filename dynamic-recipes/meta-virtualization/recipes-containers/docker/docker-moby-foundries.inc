SRC_URI += " \
    file://dockerd-daemon-use-default-system-config-when-none-i.patch;patchdir=src/import \
    file://tarexport-Optimize-image-loading-on-local-host.patch;patchdir=src/import \
    file://registry-increase-TLS-and-connection-timeouts.patch;patchdir=src/import \
    file://layer-Ensure-layer-files-are-synced-to-disk.patch;patchdir=src/import \
    file://remote_daemon-increase-containerd-default-timeouts.patch;patchdir=src/import \
    file://daemon.json.in \
"

DOCKER_MAX_CONCURRENT_DOWNLOADS ?= "3"
DOCKER_MAX_DOWNLOAD_ATTEMPTS ?= "5"
DOCKER_MAX_CONCURRENT_DOWNLOADS[doc] = "Number of image layers dockerd downloads in parallel, written into the default daemon.json as max-concurrent-downloads. Defaults to 3. Applies only when DISTRO_FEATURES holds sota and virtualization, the condition for the docker-moby append. A file in /etc/docker/daemon.json on the device replaces the default one as a whole."
DOCKER_MAX_DOWNLOAD_ATTEMPTS[doc] = "Number of times dockerd tries a layer download before failing the pull, written into the default daemon.json as max-download-attempts. Defaults to 5. Applies only when DISTRO_FEATURES holds sota and virtualization, the condition for the docker-moby append. A file in /etc/docker/daemon.json on the device replaces the default one as a whole."

do_install:append() {
    install -d ${D}${libdir}/docker
    sed -e 's/@@MAX_CONCURRENT_DOWNLOADS@@/${DOCKER_MAX_CONCURRENT_DOWNLOADS}/' \
        -e 's/@@MAX_DOWNLOAD_ATTEMPTS@@/${DOCKER_MAX_DOWNLOAD_ATTEMPTS}/' \
        ${UNPACKDIR}/daemon.json.in > ${D}${libdir}/docker/daemon.json
    chmod 0644 ${D}${libdir}/docker/daemon.json
}

FILES:${PN} += "${libdir}/docker/daemon.json"
