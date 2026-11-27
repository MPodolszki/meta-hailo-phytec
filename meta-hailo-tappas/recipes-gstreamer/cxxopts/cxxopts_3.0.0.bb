SUMMARY = "cxxopts : A lightweight C++ option parser library"

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=8de00431559a76a1b43f6fd44f8f6689"

SRC_URI = "git://github.com/jarro2783/cxxopts.git;protocol=https;branch=master"

PV = "1.0+git${SRCPV}"
SRCREV = "c74846a891b3cc3bfa992d588b1295f528d43039"

S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"

do_install(){
    install -d ${D}${includedir}/cxxopts
    cp -r ${S}/include/* ${D}${includedir}/cxxopts
}

FILES:${PN} += "/usr/include/* /usr/include/cxxopts/*"

# Git sources unpack to ${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}: wrynose's
# bitbake.conf sets that to ${BP} (and its insane check rejects a literal
# S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"); scarthgap/walnascar do not define it and unpack to
# "git", which the default below matches.
BB_GIT_DEFAULT_DESTSUFFIX ?= "git"
