CVE_PRODUCT = "linaro:op-tee trustedfirmware:op-tee"

CVE_STATUS[CVE-2021-36133] = "not-applicable-platform: applies to the NXP i.MX CSU driver, not Tegra"
CVE_STATUS[CVE-2026-40290] = "not-applicable-config: requires CFG_SECURE_PARTITION=y with S-EL0 SPs (CFG_CORE_SEL1_SPMC); plat-tegra/conf.mk forces CFG_CORE_SEL2_SPMC instead"
CVE_STATUS[CVE-2026-45702] = "not-applicable-config: same CFG_CORE_SEL1_SPMC/CFG_SECURE_PARTITION gate as CVE-2026-40290; Tegra uses CFG_CORE_SEL2_SPMC"
CVE_STATUS[CVE-2026-41514] = "not-applicable-platform: requires the Hisilicon HPRE crypto driver (CFG_HISILICON_ACC_V3), not built for Tegra"
CVE_STATUS[CVE-2026-41515] = "not-applicable-platform: requires the NXP CAAM crypto driver, not built for Tegra"
CVE_STATUS[CVE-2026-41516] = "not-applicable-platform: requires the Hisilicon HPRE crypto driver (CFG_HISILICON_ACC_V3), not built for Tegra"
CVE_STATUS[CVE-2026-53763] = "backported-patch: the L4T 39.2.2 optee_os sources already carry the GHSA-fcm8-vjhf-6vqh fix (64-bit AAD/payload counters and NIST length limits in core/crypto/aes-gcm.c)"
