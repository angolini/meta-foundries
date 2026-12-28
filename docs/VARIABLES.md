# Layer Variables

Variables that change what this layer builds, with the file that sets each one. Every variable defined in this layer carries its full description as a `[doc]` flag next to its definition. `bitbake -e <recipe>` shows that description where the variable applies. This page is the index. Add a row when a recipe, class, or fragment starts reading a new variable.

## Variables This Layer Defines

Set these in the distro configuration or `local.conf`. The defaults below are what the layer uses when nothing else sets them.

The `fioconfig` recipe assigns `FIOCONFIG_HANDLERS` with `=`, so a plain value or `+=` from the configuration has no effect. Add a handler with `FIOCONFIG_HANDLERS:append = " my-handler"`.

| Variable | Default | Defined in | What It Controls |
|----------|---------|------------|------------------|
| `SOTA_CLIENT` | `aktualizr-lite` with the `meta-foundries/platform` fragment; `aktualizr` from meta-updater without it | [`platform.conf`](../conf/fragments/platform.conf) | OTA client that `packagegroup-foundries-platform`, `fio-device-register`, and `fioconfig` install, start, and restart |
| `COMPOSE_APP_MANAGER` | `composectl composectl-aklite-apps` with the `meta-foundries/containers` fragment; empty without it | [`containers.conf`](../conf/fragments/containers.conf) | Compose-app manager that `packagegroup-foundries-containers` installs; also turns on App support in `fio-device-register` |
| `FIO_DEVICE_API` | `https://api.foundries.io/ota/devices/` | [`fio-device-register_97.bb`](../recipes-sota/fio-device-register/fio-device-register_97.bb) | Device registration endpoint compiled into `fio-device-register` |
| `FIO_OAUTH_API` | `https://app.foundries.io/oauth` | [`fio-device-register_97.bb`](../recipes-sota/fio-device-register/fio-device-register_97.bb) | OAuth endpoint compiled into `fio-device-register` |
| `COMPOSE_HTTP_TIMEOUT` | `60` | [`aktualizr-lite_98.bb`](../recipes-sota/aktualizr-lite/aktualizr-lite_98.bb) | Docker Compose client timeout in `aktualizr-lite.service` |
| `PKCS11_ENGINE_PATH` | `${libdir}/engines-3/pkcs11.so` | [`aktualizr-lite_98.bb`](../recipes-sota/aktualizr-lite/aktualizr-lite_98.bb) | PKCS#11 engine `aktualizr-lite` loads with the `hsm` PACKAGECONFIG |
| `COMPOSE_APP_STORE_ROOT` | `/var/sota/reset-apps` | [`composectl_97.bb`](../recipes-containers/composeapp/composectl_97.bb) | Blob store directory compiled into `composectl` |
| `COMPOSE_APP_COMPOSE_ROOT` | `/var/sota/compose-apps` | [`composectl_97.bb`](../recipes-containers/composeapp/composectl_97.bb) | App compose project directory compiled into `composectl` |
| `FIOCONFIG_HANDLERS` | `aktualizr-toml-update renew-client-cert`, plus one script per enabled PACKAGECONFIG | [`fioconfig_97.bb`](../recipes-support/fioconfig/fioconfig_97.bb) | Handler scripts `fioconfig` installs and runs on a configuration change |
| `FIOCONFIG_ACTIONS` | `diag reboot` with the `actions` PACKAGECONFIG, empty without it | [`fioconfig_97.bb`](../recipes-support/fioconfig/fioconfig_97.bb) | Remote actions the device offers to the backend |
| `DOCKER_MAX_CONCURRENT_DOWNLOADS` | `3` | [`docker-moby-foundries.inc`](../dynamic-recipes/meta-virtualization/recipes-containers/docker/docker-moby-foundries.inc) | `max-concurrent-downloads` in the default `daemon.json` |
| `DOCKER_MAX_DOWNLOAD_ATTEMPTS` | `5` | [`docker-moby-foundries.inc`](../dynamic-recipes/meta-virtualization/recipes-containers/docker/docker-moby-foundries.inc) | `max-download-attempts` in the default `daemon.json` |

An empty `COMPOSE_APP_MANAGER` means an OS-only image, without Apps: the device takes OS updates only, and `fio-device-register` is built without App support.

`SOTA_CLIENT` is a meta-updater variable: this layer only overrides its default through the `meta-foundries/platform` fragment.

## Variables Set Outside This Layer

This layer reads these or depends on their value, but another layer or the distro defines them.

| Variable | Where It Comes From | Why It Matters Here |
|----------|--------------------|---------------------|
| `DISTRO_FEATURES` | Distro configuration | Must hold `sota`. With `virtualization` as well, the Docker engine gets the configuration and patches of [`docker-moby-foundries.inc`](../dynamic-recipes/meta-virtualization/recipes-containers/docker/docker-moby-foundries.inc) |
| `LMP_FACTORY_TAG` | Distro configuration; documented in [`fio-device-register_97.bb`](../recipes-sota/fio-device-register/fio-device-register_97.bb) | Tag `fio-device-register` reads from `/etc/os-release` at registration time. Set it with `OS_RELEASE_FIELDS += "LMP_FACTORY_TAG"`; this layer does not touch `os-release`. The [CI of this layer](../ci/include/base.yml) sets a value for its own builds only |
| `OSTREE_OSNAME` | [meta-updater](https://github.com/uptane/meta-updater), defaults to `nodistro` | Name of the OSTree deployment. A device keeps the name it was flashed with, so set it before flashing the first device of a fleet |

## Internal Variables

These tune the behavior of a class or recipe of this layer. Change them only when you change that class or recipe.

| Variable | Defined in | What It Controls |
|----------|------------|------------------|
| `FOUNDRIES_REQUIRED_VARS` | [`foundries-sanity.bbclass`](../classes/foundries-sanity.bbclass) | Variables the sanity class stops the parse on when they are empty |
| `FOUNDRIES_WARN_IF_UNSET` | [`foundries-sanity.bbclass`](../classes/foundries-sanity.bbclass) | Variables the sanity class warns about when they are undefined |
| `FIOCONFIG_GO_TAGS` | [`fioconfig_97.bb`](../recipes-support/fioconfig/fioconfig_97.bb) | Go build tags derived from the `fioconfig` PACKAGECONFIG |
