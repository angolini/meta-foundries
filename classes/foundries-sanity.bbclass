# Copyright (c) 2026 Qualcomm Innovation Center, Inc. All rights reserved.
# SPDX-License-Identifier: MIT
#
# Parse-time checks of the configuration meta-foundries depends on, so a bad
# value stops the build early and names the variable to fix.
#
# Errors: 'sota' missing from DISTRO_FEATURES, an empty variable listed in
# FOUNDRIES_REQUIRED_VARS, an empty COMPOSE_APP_MANAGER with
# packagegroup-foundries-containers in IMAGE_INSTALL.
# Warnings: a variable listed in FOUNDRIES_WARN_IF_UNSET is undefined.
#
# Enabled by the meta-foundries/foundries-sanity configuration fragment.

# Variables that raise an error when empty.
FOUNDRIES_REQUIRED_VARS ?= "SOTA_CLIENT"
FOUNDRIES_REQUIRED_VARS[doc] = "Variables the foundries-sanity class stops the parse on when they are empty."

# Variables that raise a warning when undefined.
FOUNDRIES_WARN_IF_UNSET ?= "FIO_DEVICE_API FIO_OAUTH_API"
FOUNDRIES_WARN_IF_UNSET[doc] = "Variables the foundries-sanity class warns about when they are undefined."

addhandler foundries_sanity_eventhandler
foundries_sanity_eventhandler[eventmask] = "bb.event.ConfigParsed"

python foundries_sanity_eventhandler() {
    d = e.data

    errors = []

    if 'sota' not in (d.getVar('DISTRO_FEATURES') or '').split():
        errors.append("'sota' is missing from DISTRO_FEATURES. The distro "
                      "configuration must add it.")

    for var in (d.getVar('FOUNDRIES_REQUIRED_VARS') or '').split():
        if not (d.getVar(var) or '').strip():
            errors.append("%s is empty." % var)

    # An image without the containers packagegroup takes no Apps, so an empty
    # COMPOSE_APP_MANAGER is valid there.
    if ('packagegroup-foundries-containers' in (d.getVar('IMAGE_INSTALL') or '').split()
            and not (d.getVar('COMPOSE_APP_MANAGER') or '').strip()):
        errors.append("COMPOSE_APP_MANAGER is empty, but IMAGE_INSTALL holds "
                      "packagegroup-foundries-containers, which installs the "
                      "compose-app manager it names.")

    for var in (d.getVar('FOUNDRIES_WARN_IF_UNSET') or '').split():
        if not d.getVar(var):
            bb.warn("foundries-sanity: %s is not defined" % var)

    if errors:
        bb.fatal("foundries-sanity: configuration errors:\n  - %s"
                 % "\n  - ".join(errors))
}
