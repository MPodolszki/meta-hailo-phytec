SUMMARY = "rapidjson: A fast JSON parser/generator for C++ with both SAX/DOM style API"

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://license.txt;md5=ba04aa8f65de1396a7e59d1d746c2125"

SRC_URI = "git://github.com/Tencent/rapidjson.git;protocol=https;nobranch=1"


PV = "1.0+git${SRCPV}"
SRCREV = "6a905f9311f82d306da77bd963ec5aa5da07da9c"

S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"

do_install(){
    install -d ${D}${includedir}/rapidjson
    cp -r ${S}/include/* ${D}${includedir}/rapidjson
}

FILES_${PN} += "/usr/include/* /usr/include/rapidjson/*"

# Git sources unpack to ${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}: wrynose's
# bitbake.conf sets that to ${BP} (and its insane check rejects a literal
# S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"); scarthgap/walnascar do not define it and unpack to
# "git", which the default below matches.
BB_GIT_DEFAULT_DESTSUFFIX ?= "git"
