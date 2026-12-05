package com.viaversion.viaversion.api.protocol.version

enum class ProtocolVersion(val version: Int) {
    v1_8(47),
    v1_9(107),
    v1_9_1(108),
    v1_9_2(109),
    v1_9_3(110),
    v1_10(210),
    v1_11(315),
    v1_12(335),
    v1_13(341),
    v1_14(477),
    v1_15(573),
    v1_16(735),
    v1_17(755),
    v1_18(757),
    v1_19(759),
    v1_20(765),
    v1_21(767);

    fun newerThanOrEqualTo(other: ProtocolVersion): Boolean = this.version >= other.version
}