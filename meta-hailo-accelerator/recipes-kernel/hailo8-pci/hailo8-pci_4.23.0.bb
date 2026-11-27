DESCRIPTION = "hailo pcie driver for hailo8 \
               compiles the kernel driver for pci communication with hailo8/hailo8l/hailo8r \
               from the hailort-drivers 'hailo8' branch. Builds hailo_pci.ko, which is a \
               separate kernel module from hailo1x_pci.ko (built by hailo-pci_5.3.0.bb for \
               Hailo-10H/15/Mars) - the two use different module names, driver names \
               ('hailo' vs 'hailo1x') and PCI device IDs, so both can be loaded at the same time."

LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://../../LICENSE;md5=39bba7d2cf0ba1036f2a6e2be52fe3f0"

SRC_URI = "git://git@github.com/hailo-ai/hailort-drivers.git;protocol=https;branch=hailo8"
SRCREV = "ce1087bfe8132c99b41374e3128fc78612a3f492"

# The patch touches linux/vdma/, above S -- apply it at the root of the clone.
SRC_URI += "file://0001-vdma-take-mmap_read_lock-around-find_vma.patch;patchdir=${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"

# The udev rule belongs with the driver that creates the node, not with
# whichever application happens to need it: without it /dev/hailo0 stays
# root:root 0600 and every non-root user of the accelerator fails with
# HAILO_DRIVER_OPERATION_FAILED. It used to ship with demo-loop, which meant
# any image without the kiosk rotation -- phytec-hailo-facematch-image, for
# one -- had a Hailo-8 nobody could open.
SRC_URI += "file://99-hailo.rules"

inherit module

S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}/linux/pcie"

EXTRA_OEMAKE += "KERNEL_DIR=${STAGING_KERNEL_DIR}"
MAKE_TARGETS = "all"
MODULES_INSTALL_TARGET = "install"

do_install:append() {
    install -Dm 0644 ${UNPACKDIR}/99-hailo.rules \
        ${D}${sysconfdir}/udev/rules.d/99-hailo.rules
}

FILES:${PN} += "${sysconfdir}/udev/rules.d/99-hailo.rules"

# Git sources unpack to ${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}: wrynose's
# bitbake.conf sets that to ${BP} (and its insane check rejects a literal
# S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"); scarthgap/walnascar do not define it and unpack to
# "git", which the default below matches.
BB_GIT_DEFAULT_DESTSUFFIX ?= "git"
