SUMMARY = "Xtensor : C++ library meant for numerical analysis with multi-dimensional array expressions"
HOMEPAGE = "https://github.com/xtensor-stack/xtensor"

SRCREV_xtensor = "825c0fd8a465049c06ad89fa3911b342dbffcabf"
SRC_URI = "git://github.com/xtensor-stack/xtensor.git;name=xtensor;protocol=https;branch=master"

LICENSE = "LICENSE"
LIC_FILES_CHKSUM = "file://LICENSE;md5=5c67ec4d3eb9c5b7eed4c37e69571b93"

S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"
RDEPENDS:${PN} += "xtl"

do_install(){
    install -d ${D}${includedir}/xtensor
    cp -r ${S}/include/xtensor/* ${D}${includedir}/xtensor
}

FILES:${PN} += "/usr/include/* /usr/include/xtensor/*"

# Git sources unpack to ${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}: wrynose's
# bitbake.conf sets that to ${BP} (and its insane check rejects a literal
# S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"); scarthgap/walnascar do not define it and unpack to
# "git", which the default below matches.
BB_GIT_DEFAULT_DESTSUFFIX ?= "git"
