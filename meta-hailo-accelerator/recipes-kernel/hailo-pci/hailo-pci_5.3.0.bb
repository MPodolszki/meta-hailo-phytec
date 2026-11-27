DESCRIPTION = "hailo pcie driver \
               compiles the kernel driver for pci communication with hailo8 \
               the recipe calls the compilation process with the proper cross-compiler and kernel directory. \
               the output of the compilation (hailo_pci.ko) is copied to the target's rootfs"

LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://../../LICENSE;md5=39bba7d2cf0ba1036f2a6e2be52fe3f0"

SRC_URI = "git://git@github.com/hailo-ai/hailort-drivers.git;protocol=https;branch=master"
SRCREV = "45e5fc53c6922fd6985febfc09399653497a2082"

# The patch touches linux/vdma/, above S -- apply it at the root of the clone.
SRC_URI += "file://0001-vdma-Use-timer_delete_sync-instead-of-del_timer_sync.patch;patchdir=${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"

# Without it /dev/h1x-N stays root-only, see the rule itself. Its own file
# rather than a line in hailo8-pci's 99-hailo.rules: the rule belongs with the
# driver that creates the node, and an image may carry either driver alone.
SRC_URI += "file://99-hailo1x.rules"

inherit module

S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}/linux/pcie"

EXTRA_OEMAKE += "KERNEL_DIR=${STAGING_KERNEL_DIR}"
MAKE_TARGETS = "all"
MODULES_INSTALL_TARGET = "install"

do_install:append() {
    install -Dm 0644 ${UNPACKDIR}/99-hailo1x.rules \
        ${D}${sysconfdir}/udev/rules.d/99-hailo1x.rules
}

FILES:${PN} += "${sysconfdir}/udev/rules.d/99-hailo1x.rules"

# Git sources unpack to ${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}: wrynose's
# bitbake.conf sets that to ${BP} (and its insane check rejects a literal
# S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"); scarthgap/walnascar do not define it and unpack to
# "git", which the default below matches.
BB_GIT_DEFAULT_DESTSUFFIX ?= "git"
