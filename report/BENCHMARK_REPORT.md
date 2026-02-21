# Benchmark Report — Modbus TCP Client Performance Analysis

| Property | Value |
|---|---|
| Date | 2026-02-21T17:17:04.948813651 |
| Input file | `results.json` |
| Significance level (α) | 0.05 |
| Bootstrap iterations | 10000 |
| JMH version | 1.37 |
| JDK version | 25 |

---

## Executive Summary

**Key findings** (statistically significant after Bonferroni correction):

- **CrossLibraryReadConcurrentBenchmark** [quantity=1]: J2MOD is 36101,1% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=1]: J2MOD is 1,9% faster than MYMODBUS_FFM_VT (Cohen's d: negligible, Cliff's δ: negligible, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=1]: J2MOD is 9,9% faster than MYMODBUS_FFM_PT (Cohen's d: negligible, Cliff's δ: small, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=1]: MYMODBUS_FFM_VT is 99,7% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=1]: MYMODBUS_FFM_PT is 99,7% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=1]: MYMODBUS_FFM_VT is 7,9% faster than MYMODBUS_FFM_PT (Cohen's d: negligible, Cliff's δ: small, tests agree)
- **CrossLibraryReadBenchmark** [quantity=125]: J2MOD is 85965,4% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadBenchmark** [quantity=125]: J2MOD is 2,1% faster than MYMODBUS_FFM_VT (Cohen's d: negligible, Cliff's δ: negligible, tests disagree — see discussion)
- **CrossLibraryReadBenchmark** [quantity=125]: J2MOD is 7,9% faster than MYMODBUS_FFM_PT (Cohen's d: negligible, Cliff's δ: small, tests agree)
- **CrossLibraryReadBenchmark** [quantity=125]: MYMODBUS_FFM_VT is 99,9% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadBenchmark** [quantity=125]: MYMODBUS_FFM_PT is 99,9% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadBenchmark** [quantity=125]: MYMODBUS_FFM_VT is 5,7% faster than MYMODBUS_FFM_PT (Cohen's d: negligible, Cliff's δ: small, tests agree)
- **CrossLibraryReadBenchmark** [quantity=1]: J2MOD is 108836,0% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadBenchmark** [quantity=1]: J2MOD is 6,6% faster than MYMODBUS_FFM_VT (Cohen's d: negligible, Cliff's δ: negligible, tests agree)
- **CrossLibraryReadBenchmark** [quantity=1]: J2MOD is 38,4% faster than MYMODBUS_FFM_PT (Cohen's d: small, Cliff's δ: large, tests agree)
- **CrossLibraryReadBenchmark** [quantity=1]: MYMODBUS_FFM_VT is 99,9% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadBenchmark** [quantity=1]: MYMODBUS_FFM_PT is 99,9% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadBenchmark** [quantity=1]: MYMODBUS_FFM_VT is 29,9% faster than MYMODBUS_FFM_PT (Cohen's d: small, Cliff's δ: medium, tests agree)
- **CrossLibraryWriteBenchmark** [quantity=32]: J2MOD is 72926,4% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryWriteBenchmark** [quantity=32]: MYMODBUS_FFM_VT is 4,9% faster than J2MOD (Cohen's d: negligible, Cliff's δ: negligible, tests agree)
- **CrossLibraryWriteBenchmark** [quantity=32]: J2MOD is 5,7% faster than MYMODBUS_FFM_PT (Cohen's d: negligible, Cliff's δ: small, tests agree)
- **CrossLibraryWriteBenchmark** [quantity=32]: MYMODBUS_FFM_VT is 99,9% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryWriteBenchmark** [quantity=32]: MYMODBUS_FFM_PT is 99,9% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryWriteBenchmark** [quantity=32]: MYMODBUS_FFM_VT is 11,1% faster than MYMODBUS_FFM_PT (Cohen's d: small, Cliff's δ: small, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=125]: J2MOD is 27239,5% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=125]: MYMODBUS_FFM_VT is 2,9% faster than J2MOD (Cohen's d: negligible, Cliff's δ: negligible, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=125]: MYMODBUS_FFM_PT is 7,0% faster than J2MOD (Cohen's d: negligible, Cliff's δ: negligible, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=125]: MYMODBUS_FFM_VT is 99,6% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=125]: MYMODBUS_FFM_PT is 99,7% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=125]: MYMODBUS_FFM_PT is 4,2% faster than MYMODBUS_FFM_VT (Cohen's d: negligible, Cliff's δ: negligible, tests agree)
- **CrossLibraryReadBenchmark** [quantity=32]: J2MOD is 107026,3% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadBenchmark** [quantity=32]: J2MOD is 9,2% faster than MYMODBUS_FFM_VT (Cohen's d: negligible, Cliff's δ: small, tests agree)
- **CrossLibraryReadBenchmark** [quantity=32]: J2MOD is 23,8% faster than MYMODBUS_FFM_PT (Cohen's d: small, Cliff's δ: large, tests agree)
- **CrossLibraryReadBenchmark** [quantity=32]: MYMODBUS_FFM_VT is 99,9% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadBenchmark** [quantity=32]: MYMODBUS_FFM_PT is 99,9% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadBenchmark** [quantity=32]: MYMODBUS_FFM_VT is 13,4% faster than MYMODBUS_FFM_PT (Cohen's d: negligible, Cliff's δ: medium, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=32]: J2MOD is 34411,1% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=32]: J2MOD is 0,3% faster than MYMODBUS_FFM_VT (Cohen's d: negligible, Cliff's δ: negligible, tests disagree — see discussion)
- **CrossLibraryReadConcurrentBenchmark** [quantity=32]: J2MOD is 5,6% faster than MYMODBUS_FFM_PT (Cohen's d: negligible, Cliff's δ: small, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=32]: MYMODBUS_FFM_VT is 99,7% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=32]: MYMODBUS_FFM_PT is 99,7% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryReadConcurrentBenchmark** [quantity=32]: MYMODBUS_FFM_VT is 5,2% faster than MYMODBUS_FFM_PT (Cohen's d: negligible, Cliff's δ: negligible, tests agree)
- **CrossLibraryWriteBenchmark** [quantity=1]: J2MOD is 93830,5% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryWriteBenchmark** [quantity=1]: J2MOD is 8,9% faster than MYMODBUS_FFM_VT (Cohen's d: negligible, Cliff's δ: small, tests agree)
- **CrossLibraryWriteBenchmark** [quantity=1]: J2MOD is 26,5% faster than MYMODBUS_FFM_PT (Cohen's d: small, Cliff's δ: large, tests agree)
- **CrossLibraryWriteBenchmark** [quantity=1]: MYMODBUS_FFM_VT is 99,9% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryWriteBenchmark** [quantity=1]: MYMODBUS_FFM_PT is 99,9% faster than MODBUS4J (Cohen's d: large, Cliff's δ: large, tests agree)
- **CrossLibraryWriteBenchmark** [quantity=1]: MYMODBUS_FFM_VT is 16,1% faster than MYMODBUS_FFM_PT (Cohen's d: small, Cliff's δ: small, tests agree)

**Internal overhead** (VT vs PLATFORM):

- [qty=300, sessions=32]: VT mode is 98,9% faster (large effect)
- [qty=300, sessions=1]: VT mode is 98,0% faster (large effect)
- [qty=64, sessions=8]: VT mode is 98,8% faster (large effect)
- [qty=1, sessions=1]: VT mode is 98,4% faster (large effect)
- [qty=300, sessions=8]: VT mode is 98,4% faster (large effect)
- [qty=1, sessions=8]: VT mode is 98,7% faster (large effect)
- [qty=64, sessions=32]: VT mode is 98,8% faster (large effect)
- [qty=64, sessions=1]: VT mode is 98,2% faster (large effect)
- [qty=1, sessions=32]: VT mode is 99,0% faster (large effect)

---

## Methodology

### Benchmark Configuration

| Benchmark | Mode | Forks | Warmup | Measurement | Threads |
|---|---|---|---|---|---|
| CrossLibraryReadBenchmark | thrpt | 2 | 5 × 1 s | 10 × 3 s | 1 |
| CrossLibraryReadConcurrentBenchmark | thrpt | 2 | 5 × 1 s | 10 × 3 s | 4 |
| CrossLibraryWriteBenchmark | thrpt | 2 | 5 × 1 s | 10 × 3 s | 1 |
| InternalOverheadBenchmark | thrpt | 1 | 3 × 1 s | 7 × 2 s | 1 |

### Statistical Methods

| Test | Type | Purpose |
|---|---|---|
| Welch's t-test | Parametric | Tests mean difference significance |
| Mann-Whitney U | Non-parametric | Tests stochastic dominance (robust to skew) |
| Cohen's d | Parametric effect size | Quantifies magnitude of difference |
| Cliff's delta | Non-parametric effect size | Ordinal effect size (robust to skew) |
| Bonferroni correction | Multiple testing | Controls family-wise error rate |
| Kolmogorov-Smirnov | Normality test | Assesses parametric assumption validity |
| Bootstrap (percentile method) | Resampling | 10.000 iterations for p50/p95/p99/p99.9 CIs |

**Dual testing protocol**: when parametric and non-parametric tests agree, the conclusion is robust. When they disagree, the distribution shape is discussed.

**Effect size thresholds**:
- Cohen's d: |d| < 0.2 negligible, < 0.5 small, < 0.8 medium, ≥ 0.8 large
- Cliff's δ: |δ| < 0.147 negligible, < 0.33 small, < 0.474 medium, ≥ 0.474 large

---

## 1. Cross-Library Read Performance

![CrossLibraryReadBenchmark — Latency Distribution](charts/crosslibraryreadbenchmark_boxplot.png)

### 1.1 Latency Distribution

| Impl | Params | n | p50 | p95 | p99 | p99.9 | Mean ± StdDev | Unit |
|---|---|---:|---:|---:|---:|---:|---|---|
| J2MOD | quantity=1 | 20 | 0,02 | 0,02 | 0,02 | 0,02 | 0,02 ± 0,00 | ops/us |
| J2MOD | quantity=32 | 20 | 0,02 | 0,02 | 0,02 | 0,02 | 0,02 ± 0,01 | ops/us |
| J2MOD | quantity=125 | 20 | 0,02 | 0,02 | 0,02 | 0,02 | 0,02 ± 0,00 | ops/us |
| MODBUS4J | quantity=1 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 ± 0,00 | ops/us |
| MODBUS4J | quantity=32 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 ± 0,00 | ops/us |
| MODBUS4J | quantity=125 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 ± 0,00 | ops/us |
| MYMODBUS_FFM_VT | quantity=1 | 20 | 0,02 | 0,03 | 0,03 | 0,03 | 0,02 ± 0,00 | ops/us |
| MYMODBUS_FFM_VT | quantity=32 | 20 | 0,02 | 0,02 | 0,02 | 0,02 | 0,02 ± 0,00 | ops/us |
| MYMODBUS_FFM_VT | quantity=125 | 20 | 0,02 | 0,02 | 0,02 | 0,02 | 0,02 ± 0,00 | ops/us |
| MYMODBUS_FFM_PT | quantity=1 | 20 | 0,02 | 0,02 | 0,02 | 0,02 | 0,02 ± 0,00 | ops/us |
| MYMODBUS_FFM_PT | quantity=32 | 20 | 0,02 | 0,02 | 0,02 | 0,02 | 0,02 ± 0,00 | ops/us |
| MYMODBUS_FFM_PT | quantity=125 | 20 | 0,01 | 0,02 | 0,02 | 0,02 | 0,01 ± 0,00 | ops/us |
| J2MOD | quantity=1 | 688.161 | 40,70 | 72,70 | 131,07 | 310,19 | 46,02 ± 25,57 | us/op |
| J2MOD | quantity=32 | 710.321 | 41,41 | 70,14 | 131,07 | 366,08 | 46,80 ± 26,60 | us/op |
| J2MOD | quantity=125 | 1.028.432 | 51,33 | 96,90 | 158,46 | 336,38 | 58,27 ± 43,22 | us/op |
| MODBUS4J | quantity=1 | 1.200 | 50135,04 | 50266,11 | 50396,53 | 51484,95 | 50130,45 ± 162,70 | us/op |
| MODBUS4J | quantity=32 | 1.201 | 50200,58 | 50331,65 | 50987,01 | 55268,74 | 50139,62 ± 1465,00 | us/op |
| MODBUS4J | quantity=125 | 1.200 | 50135,04 | 50331,65 | 50462,72 | 50659,33 | 50147,82 ± 171,20 | us/op |
| MYMODBUS_FFM_VT | quantity=1 | 429.690 | 41,22 | 95,87 | 147,48 | 306,69 | 49,04 ± 33,91 | us/op |
| MYMODBUS_FFM_VT | quantity=32 | 795.195 | 44,22 | 90,24 | 154,11 | 360,35 | 51,12 ± 36,56 | us/op |
| MYMODBUS_FFM_VT | quantity=125 | 1.007.225 | 51,84 | 102,14 | 182,27 | 409,09 | 59,49 ± 50,22 | us/op |
| MYMODBUS_FFM_PT | quantity=1 | 940.809 | 49,15 | 135,17 | 231,94 | 462,43 | 63,69 ± 51,22 | us/op |
| MYMODBUS_FFM_PT | quantity=32 | 1.033.754 | 47,55 | 108,67 | 181,50 | 374,78 | 57,96 ± 34,80 | us/op |
| MYMODBUS_FFM_PT | quantity=125 | 953.122 | 53,12 | 112,77 | 181,50 | 376,83 | 62,87 ± 30,59 | us/op |

### 1.2 Statistical Comparison

| Params | J2MOD (mean) | MODBUS4J (mean) | Diff% | Welch p | MW p | Cohen's d | Cliff's δ | Sig? | Agree? |
|---|---:|---:|---:|---:|---:|---:|---:|---|---|
| quantity=125 | 58,27 | 50147,82 | +85965,4% | 0,00e+00 | 0,00e+00 | -1149,143 (large) | -1,000 (large) | **YES** | yes |
| quantity=125 | 58,27 | 59,49 | +2,1% | 3,45e-01 | 1,06e-14 | -0,026 (negligible) | -0,028 (negligible) | **YES** | **NO** |
| quantity=125 | 58,27 | 62,87 | +7,9% | 6,33e-33 | 0,00e+00 | -0,122 (negligible) | -0,243 (small) | **YES** | yes |
| quantity=125 | 50147,82 | 59,49 | -99,9% | 0,00e+00 | 0,00e+00 | 991,053 (large) | 1,000 (large) | **YES** | yes |
| quantity=125 | 50147,82 | 62,87 | -99,9% | 0,00e+00 | 0,00e+00 | 1606,872 (large) | 1,000 (large) | **YES** | yes |
| quantity=125 | 59,49 | 62,87 | +5,7% | 7,71e-52 | 0,00e+00 | -0,081 (negligible) | -0,217 (small) | **YES** | yes |
| quantity=1 | 46,02 | 50130,45 | +108836,0% | 0,00e+00 | 0,00e+00 | -1894,803 (large) | -1,000 (large) | **YES** | yes |
| quantity=1 | 46,02 | 49,04 | +6,6% | 1,10e-40 | 1,22e-74 | -0,104 (negligible) | -0,067 (negligible) | **YES** | yes |
| quantity=1 | 46,02 | 63,69 | +38,4% | 0,00e+00 | 0,00e+00 | -0,417 (small) | -0,546 (large) | **YES** | yes |
| quantity=1 | 50130,45 | 49,04 | -99,9% | 0,00e+00 | 0,00e+00 | 1433,782 (large) | 1,000 (large) | **YES** | yes |
| quantity=1 | 50130,45 | 63,69 | -99,9% | 0,00e+00 | 0,00e+00 | 971,855 (large) | 1,000 (large) | **YES** | yes |
| quantity=1 | 49,04 | 63,69 | +29,9% | 0,00e+00 | 0,00e+00 | -0,315 (small) | -0,463 (medium) | **YES** | yes |
| quantity=32 | 46,80 | 50139,62 | +107026,3% | 0,00e+00 | 0,00e+00 | -761,604 (large) | -1,000 (large) | **YES** | yes |
| quantity=32 | 46,80 | 51,12 | +9,2% | 1,02e-125 | 0,00e+00 | -0,134 (negligible) | -0,266 (small) | **YES** | yes |
| quantity=32 | 46,80 | 57,96 | +23,8% | 0,00e+00 | 0,00e+00 | -0,352 (small) | -0,569 (large) | **YES** | yes |
| quantity=32 | 50139,62 | 51,12 | -99,9% | 0,00e+00 | 0,00e+00 | 741,064 (large) | 1,000 (large) | **YES** | yes |
| quantity=32 | 50139,62 | 57,96 | -99,9% | 0,00e+00 | 0,00e+00 | 823,551 (large) | 1,000 (large) | **YES** | yes |
| quantity=32 | 51,12 | 57,96 | +13,4% | 9,57e-263 | 0,00e+00 | -0,192 (negligible) | -0,344 (medium) | **YES** | yes |

*Adjusted α (Bonferroni) = 0,0010*

![CrossLibraryReadBenchmark — p99 Comparison](charts/crosslibraryreadbenchmark_p99_bars.png)

### 1.3 Percentile Analysis (Bootstrap CIs)

| Impl | Params | Percentile | Value | 95% CI Low | 95% CI High |
|---|---|---|---:|---:|---:|
| J2MOD | quantity=1 | p50 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=1 | p95 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=1 | p99 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=1 | p99.9 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=32 | p50 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=32 | p95 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=32 | p99 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=32 | p99.9 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=125 | p50 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=125 | p95 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=125 | p99 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=125 | p99.9 | 0,02 | 0,02 | 0,02 |
| MODBUS4J | quantity=1 | p50 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=1 | p95 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=1 | p99 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=1 | p99.9 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=32 | p50 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=32 | p95 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=32 | p99 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=32 | p99.9 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=125 | p50 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=125 | p95 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=125 | p99 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=125 | p99.9 | 0,00 | 0,00 | 0,00 |
| MYMODBUS_FFM_VT | quantity=1 | p50 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=1 | p95 | 0,03 | 0,02 | 0,03 |
| MYMODBUS_FFM_VT | quantity=1 | p99 | 0,03 | 0,02 | 0,03 |
| MYMODBUS_FFM_VT | quantity=1 | p99.9 | 0,03 | 0,02 | 0,03 |
| MYMODBUS_FFM_VT | quantity=32 | p50 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=32 | p95 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=32 | p99 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=32 | p99.9 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=125 | p50 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=125 | p95 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=125 | p99 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=125 | p99.9 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=1 | p50 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=1 | p95 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=1 | p99 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=1 | p99.9 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=32 | p50 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=32 | p95 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=32 | p99 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=32 | p99.9 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=125 | p50 | 0,01 | 0,01 | 0,02 |
| MYMODBUS_FFM_PT | quantity=125 | p95 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=125 | p99 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=125 | p99.9 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=1 | p50 | 40,70 | 40,64 | 40,77 |
| J2MOD | quantity=1 | p95 | 72,70 | 70,91 | 73,98 |
| J2MOD | quantity=1 | p99 | 131,07 | 130,30 | 140,80 |
| J2MOD | quantity=1 | p99.9 | 310,19 | 274,94 | 333,82 |
| J2MOD | quantity=32 | p50 | 41,41 | 41,28 | 41,41 |
| J2MOD | quantity=32 | p95 | 70,14 | 68,74 | 71,93 |
| J2MOD | quantity=32 | p99 | 131,07 | 126,21 | 136,45 |
| J2MOD | quantity=32 | p99.9 | 366,08 | 334,85 | 502,27 |
| J2MOD | quantity=125 | p50 | 51,33 | 51,26 | 51,39 |
| J2MOD | quantity=125 | p95 | 96,90 | 95,87 | 99,33 |
| J2MOD | quantity=125 | p99 | 158,46 | 156,16 | 165,38 |
| J2MOD | quantity=125 | p99.9 | 336,38 | 316,42 | 442,37 |
| MODBUS4J | quantity=1 | p50 | 50135,04 | 50135,04 | 50135,04 |
| MODBUS4J | quantity=1 | p95 | 50266,11 | 50266,11 | 50266,11 |
| MODBUS4J | quantity=1 | p99 | 50396,53 | 50331,65 | 50397,18 |
| MODBUS4J | quantity=1 | p99.9 | 51484,95 | 50659,33 | 51511,30 |
| MODBUS4J | quantity=32 | p50 | 50200,58 | 50135,04 | 50200,58 |
| MODBUS4J | quantity=32 | p95 | 50331,65 | 50331,65 | 50397,18 |
| MODBUS4J | quantity=32 | p99 | 50987,01 | 50462,72 | 51445,76 |
| MODBUS4J | quantity=32 | p99.9 | 55268,74 | 52859,11 | 55705,60 |
| MODBUS4J | quantity=125 | p50 | 50135,04 | 50135,04 | 50135,04 |
| MODBUS4J | quantity=125 | p95 | 50331,65 | 50331,65 | 50331,65 |
| MODBUS4J | quantity=125 | p99 | 50462,72 | 50397,18 | 50528,26 |
| MODBUS4J | quantity=125 | p99.9 | 50659,33 | 50580,62 | 50659,33 |
| MYMODBUS_FFM_VT | quantity=1 | p50 | 41,22 | 41,15 | 41,28 |
| MYMODBUS_FFM_VT | quantity=1 | p95 | 95,87 | 94,59 | 96,90 |
| MYMODBUS_FFM_VT | quantity=1 | p99 | 147,48 | 140,29 | 150,78 |
| MYMODBUS_FFM_VT | quantity=1 | p99.9 | 306,69 | 279,04 | 365,57 |
| MYMODBUS_FFM_VT | quantity=32 | p50 | 44,22 | 44,22 | 44,35 |
| MYMODBUS_FFM_VT | quantity=32 | p95 | 90,24 | 90,24 | 93,06 |
| MYMODBUS_FFM_VT | quantity=32 | p99 | 154,11 | 149,76 | 161,54 |
| MYMODBUS_FFM_VT | quantity=32 | p99.9 | 360,35 | 343,04 | 420,35 |
| MYMODBUS_FFM_VT | quantity=125 | p50 | 51,84 | 51,65 | 51,84 |
| MYMODBUS_FFM_VT | quantity=125 | p95 | 102,14 | 99,58 | 102,78 |
| MYMODBUS_FFM_VT | quantity=125 | p99 | 182,27 | 172,80 | 185,34 |
| MYMODBUS_FFM_VT | quantity=125 | p99.9 | 409,09 | 359,42 | 509,44 |
| MYMODBUS_FFM_PT | quantity=1 | p50 | 49,15 | 48,96 | 49,44 |
| MYMODBUS_FFM_PT | quantity=1 | p95 | 135,17 | 132,61 | 135,94 |
| MYMODBUS_FFM_PT | quantity=1 | p99 | 231,94 | 228,61 | 240,90 |
| MYMODBUS_FFM_PT | quantity=1 | p99.9 | 462,43 | 409,60 | 533,50 |
| MYMODBUS_FFM_PT | quantity=32 | p50 | 47,55 | 47,42 | 47,62 |
| MYMODBUS_FFM_PT | quantity=32 | p95 | 108,67 | 106,88 | 109,70 |
| MYMODBUS_FFM_PT | quantity=32 | p99 | 181,50 | 174,85 | 187,65 |
| MYMODBUS_FFM_PT | quantity=32 | p99.9 | 374,78 | 345,60 | 389,63 |
| MYMODBUS_FFM_PT | quantity=125 | p50 | 53,12 | 52,99 | 53,12 |
| MYMODBUS_FFM_PT | quantity=125 | p95 | 112,77 | 111,23 | 113,79 |
| MYMODBUS_FFM_PT | quantity=125 | p99 | 181,50 | 176,38 | 186,88 |
| MYMODBUS_FFM_PT | quantity=125 | p99.9 | 376,83 | 339,45 | 395,26 |

![CrossLibraryReadBenchmark — Payload Scaling](charts/crosslibraryreadbenchmark_scaling.png)

### 1.4 Payload Scaling

See scaling chart above for p50 latency vs payload size per implementation.

### 1.5 Cross-Fork Consistency

| Impl | Params | Fork Means | CV | Consistent? |
|---|---|---|---:|---|
| J2MOD | quantity=1 | [0,02, 0,02] | 0,055 | yes |
| J2MOD | quantity=32 | [0,01, 0,02] | 0,345 | **NO — unstable** |
| J2MOD | quantity=125 | [0,02, 0,02] | 0,030 | yes |
| MODBUS4J | quantity=1 | [0,00, 0,00] | 0,001 | yes |
| MODBUS4J | quantity=32 | [0,00, 0,00] | 0,000 | yes |
| MODBUS4J | quantity=125 | [0,00, 0,00] | 0,000 | yes |
| MYMODBUS_FFM_VT | quantity=1 | [0,02, 0,02] | 0,041 | yes |
| MYMODBUS_FFM_VT | quantity=32 | [0,02, 0,02] | 0,037 | yes |
| MYMODBUS_FFM_VT | quantity=125 | [0,02, 0,01] | 0,211 | **NO — unstable** |
| MYMODBUS_FFM_PT | quantity=1 | [0,02, 0,02] | 0,093 | yes |
| MYMODBUS_FFM_PT | quantity=32 | [0,02, 0,02] | 0,053 | yes |
| MYMODBUS_FFM_PT | quantity=125 | [0,01, 0,01] | 0,180 | **NO — unstable** |
| J2MOD | quantity=1 | [44,89, 47,09] | 0,034 | yes |
| J2MOD | quantity=32 | [44,77, 48,66] | 0,059 | yes |
| J2MOD | quantity=125 | [57,04, 59,55] | 0,031 | yes |
| MODBUS4J | quantity=1 | [50138,86, 50122,04] | 0,000 | yes |
| MODBUS4J | quantity=32 | [50097,41, 50181,90] | 0,001 | yes |
| MODBUS4J | quantity=125 | [50140,72, 50154,92] | 0,000 | yes |
| MYMODBUS_FFM_VT | quantity=1 | [50,28, 48,84] | 0,021 | yes |
| MYMODBUS_FFM_VT | quantity=32 | [49,91, 52,31] | 0,033 | yes |
| MYMODBUS_FFM_VT | quantity=125 | [59,94, 59,06] | 0,010 | yes |
| MYMODBUS_FFM_PT | quantity=1 | [70,01, 58,41] | 0,128 | **NO — unstable** |
| MYMODBUS_FFM_PT | quantity=32 | [58,22, 57,70] | 0,006 | yes |
| MYMODBUS_FFM_PT | quantity=125 | [62,86, 62,88] | 0,000 | yes |

---

## 2. Cross-Library Write Performance

![CrossLibraryWriteBenchmark — Latency Distribution](charts/crosslibrarywritebenchmark_boxplot.png)

### 2.1 Latency Distribution

| Impl | Params | n | p50 | p95 | p99 | p99.9 | Mean ± StdDev | Unit |
|---|---|---:|---:|---:|---:|---:|---|---|
| J2MOD | quantity=1 | 19 | 0,02 | 0,02 | 0,02 | 0,02 | 0,02 ± 0,00 | ops/us |
| J2MOD | quantity=32 | 20 | 0,02 | 0,02 | 0,02 | 0,02 | 0,02 ± 0,00 | ops/us |
| MODBUS4J | quantity=1 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 ± 0,00 | ops/us |
| MODBUS4J | quantity=32 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 ± 0,00 | ops/us |
| MYMODBUS_FFM_VT | quantity=1 | 20 | 0,02 | 0,02 | 0,02 | 0,02 | 0,02 ± 0,01 | ops/us |
| MYMODBUS_FFM_VT | quantity=32 | 20 | 0,02 | 0,02 | 0,02 | 0,02 | 0,01 ± 0,00 | ops/us |
| MYMODBUS_FFM_PT | quantity=1 | 20 | 0,01 | 0,02 | 0,02 | 0,02 | 0,01 ± 0,00 | ops/us |
| MYMODBUS_FFM_PT | quantity=32 | 20 | 0,01 | 0,02 | 0,02 | 0,02 | 0,01 ± 0,00 | ops/us |
| J2MOD | quantity=1 | 954.515 | 46,53 | 93,70 | 153,09 | 295,16 | 53,38 ± 25,20 | us/op |
| J2MOD | quantity=32 | 872.650 | 56,06 | 139,52 | 224,00 | 490,34 | 68,67 ± 56,51 | us/op |
| MODBUS4J | quantity=1 | 1.200 | 50135,04 | 50331,65 | 50397,18 | 51013,03 | 50135,91 ± 155,43 | us/op |
| MODBUS4J | quantity=32 | 1.200 | 50135,04 | 50331,65 | 50397,18 | 50750,88 | 50147,22 ± 142,76 | us/op |
| MYMODBUS_FFM_VT | quantity=1 | 1.030.522 | 50,69 | 106,24 | 167,17 | 290,30 | 58,14 ± 30,58 | us/op |
| MYMODBUS_FFM_VT | quantity=32 | 917.509 | 57,22 | 115,33 | 188,42 | 305,66 | 65,31 ± 28,50 | us/op |
| MYMODBUS_FFM_PT | quantity=1 | 887.665 | 55,68 | 132,86 | 212,99 | 366,08 | 67,50 ± 34,99 | us/op |
| MYMODBUS_FFM_PT | quantity=32 | 825.750 | 61,63 | 136,19 | 215,81 | 366,21 | 72,57 ± 34,40 | us/op |

### 2.2 Statistical Comparison

| Params | J2MOD (mean) | MODBUS4J (mean) | Diff% | Welch p | MW p | Cohen's d | Cliff's δ | Sig? | Agree? |
|---|---:|---:|---:|---:|---:|---:|---:|---|---|
| quantity=32 | 68,67 | 50147,22 | +72926,4% | 0,00e+00 | 0,00e+00 | -882,976 (large) | -1,000 (large) | **YES** | yes |
| quantity=32 | 68,67 | 65,31 | -4,9% | 6,07e-34 | 8,26e-40 | 0,076 (negligible) | -0,048 (negligible) | **YES** | yes |
| quantity=32 | 68,67 | 72,57 | +5,7% | 6,93e-29 | 0,00e+00 | -0,083 (negligible) | -0,254 (small) | **YES** | yes |
| quantity=32 | 50147,22 | 65,31 | -99,9% | 0,00e+00 | 0,00e+00 | 1730,135 (large) | 1,000 (large) | **YES** | yes |
| quantity=32 | 50147,22 | 72,57 | -99,9% | 0,00e+00 | 0,00e+00 | 1438,656 (large) | 1,000 (large) | **YES** | yes |
| quantity=32 | 65,31 | 72,57 | +11,1% | 3,98e-300 | 0,00e+00 | -0,231 (small) | -0,221 (small) | **YES** | yes |
| quantity=1 | 53,38 | 50135,91 | +93830,5% | 0,00e+00 | 0,00e+00 | -1942,645 (large) | -1,000 (large) | **YES** | yes |
| quantity=1 | 53,38 | 58,14 | +8,9% | 1,83e-145 | 0,00e+00 | -0,170 (negligible) | -0,266 (small) | **YES** | yes |
| quantity=1 | 53,38 | 67,50 | +26,5% | 0,00e+00 | 0,00e+00 | -0,466 (small) | -0,541 (large) | **YES** | yes |
| quantity=1 | 50135,91 | 58,14 | -99,9% | 0,00e+00 | 0,00e+00 | 1614,369 (large) | 1,000 (large) | **YES** | yes |
| quantity=1 | 50135,91 | 67,50 | -99,9% | 0,00e+00 | 0,00e+00 | 1413,356 (large) | 1,000 (large) | **YES** | yes |
| quantity=1 | 58,14 | 67,50 | +16,1% | 0,00e+00 | 0,00e+00 | -0,286 (small) | -0,308 (small) | **YES** | yes |

*Adjusted α (Bonferroni) = 0,0010*

![CrossLibraryWriteBenchmark — p99 Comparison](charts/crosslibrarywritebenchmark_p99_bars.png)

### 2.3 Percentile Analysis (Bootstrap CIs)

| Impl | Params | Percentile | Value | 95% CI Low | 95% CI High |
|---|---|---|---:|---:|---:|
| J2MOD | quantity=1 | p50 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=1 | p95 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=1 | p99 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=1 | p99.9 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=32 | p50 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=32 | p95 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=32 | p99 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=32 | p99.9 | 0,02 | 0,02 | 0,02 |
| MODBUS4J | quantity=1 | p50 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=1 | p95 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=1 | p99 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=1 | p99.9 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=32 | p50 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=32 | p95 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=32 | p99 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=32 | p99.9 | 0,00 | 0,00 | 0,00 |
| MYMODBUS_FFM_VT | quantity=1 | p50 | 0,02 | 0,01 | 0,02 |
| MYMODBUS_FFM_VT | quantity=1 | p95 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=1 | p99 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=1 | p99.9 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=32 | p50 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=32 | p95 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=32 | p99 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_VT | quantity=32 | p99.9 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=1 | p50 | 0,01 | 0,01 | 0,01 |
| MYMODBUS_FFM_PT | quantity=1 | p95 | 0,02 | 0,01 | 0,02 |
| MYMODBUS_FFM_PT | quantity=1 | p99 | 0,02 | 0,01 | 0,02 |
| MYMODBUS_FFM_PT | quantity=1 | p99.9 | 0,02 | 0,01 | 0,02 |
| MYMODBUS_FFM_PT | quantity=32 | p50 | 0,01 | 0,01 | 0,01 |
| MYMODBUS_FFM_PT | quantity=32 | p95 | 0,02 | 0,01 | 0,02 |
| MYMODBUS_FFM_PT | quantity=32 | p99 | 0,02 | 0,01 | 0,02 |
| MYMODBUS_FFM_PT | quantity=32 | p99.9 | 0,02 | 0,01 | 0,02 |
| J2MOD | quantity=1 | p50 | 46,53 | 46,46 | 46,59 |
| J2MOD | quantity=1 | p95 | 93,70 | 92,03 | 95,10 |
| J2MOD | quantity=1 | p99 | 153,09 | 147,97 | 157,18 |
| J2MOD | quantity=1 | p99.9 | 295,16 | 278,01 | 318,46 |
| J2MOD | quantity=32 | p50 | 56,06 | 56,00 | 56,26 |
| J2MOD | quantity=32 | p95 | 139,52 | 138,50 | 141,06 |
| J2MOD | quantity=32 | p99 | 224,00 | 219,13 | 228,86 |
| J2MOD | quantity=32 | p99.9 | 490,34 | 424,96 | 573,44 |
| MODBUS4J | quantity=1 | p50 | 50135,04 | 50135,04 | 50135,04 |
| MODBUS4J | quantity=1 | p95 | 50331,65 | 50266,11 | 50331,65 |
| MODBUS4J | quantity=1 | p99 | 50397,18 | 50397,18 | 50462,72 |
| MODBUS4J | quantity=1 | p99.9 | 51013,03 | 50567,45 | 51052,54 |
| MODBUS4J | quantity=32 | p50 | 50135,04 | 50135,04 | 50135,04 |
| MODBUS4J | quantity=32 | p95 | 50331,65 | 50331,65 | 50331,65 |
| MODBUS4J | quantity=32 | p99 | 50397,18 | 50331,65 | 50397,18 |
| MODBUS4J | quantity=32 | p99.9 | 50750,88 | 50462,72 | 50790,40 |
| MYMODBUS_FFM_VT | quantity=1 | p50 | 50,69 | 50,56 | 50,75 |
| MYMODBUS_FFM_VT | quantity=1 | p95 | 106,24 | 104,58 | 107,90 |
| MYMODBUS_FFM_VT | quantity=1 | p99 | 167,17 | 162,82 | 171,52 |
| MYMODBUS_FFM_VT | quantity=1 | p99.9 | 290,30 | 283,65 | 305,15 |
| MYMODBUS_FFM_VT | quantity=32 | p50 | 57,22 | 57,02 | 57,22 |
| MYMODBUS_FFM_VT | quantity=32 | p95 | 115,33 | 113,27 | 116,22 |
| MYMODBUS_FFM_VT | quantity=32 | p99 | 188,42 | 181,50 | 193,79 |
| MYMODBUS_FFM_VT | quantity=32 | p99.9 | 305,66 | 292,86 | 316,42 |
| MYMODBUS_FFM_PT | quantity=1 | p50 | 55,68 | 55,42 | 55,74 |
| MYMODBUS_FFM_PT | quantity=1 | p95 | 132,86 | 130,94 | 134,40 |
| MYMODBUS_FFM_PT | quantity=1 | p99 | 212,99 | 207,62 | 224,26 |
| MYMODBUS_FFM_PT | quantity=1 | p99.9 | 366,08 | 356,35 | 384,00 |
| MYMODBUS_FFM_PT | quantity=32 | p50 | 61,63 | 61,38 | 61,70 |
| MYMODBUS_FFM_PT | quantity=32 | p95 | 136,19 | 133,38 | 136,70 |
| MYMODBUS_FFM_PT | quantity=32 | p99 | 215,81 | 206,59 | 217,60 |
| MYMODBUS_FFM_PT | quantity=32 | p99.9 | 366,21 | 345,60 | 394,24 |

![CrossLibraryWriteBenchmark — Payload Scaling](charts/crosslibrarywritebenchmark_scaling.png)

### 2.4 Payload Scaling

See scaling chart above for p50 latency vs payload size per implementation.

### 2.5 Cross-Fork Consistency

| Impl | Params | Fork Means | CV | Consistent? |
|---|---|---|---:|---|
| J2MOD | quantity=1 | [0,02, 0,02] | 0,043 | yes |
| J2MOD | quantity=32 | [0,02, 0,02] | 0,065 | yes |
| MODBUS4J | quantity=1 | [0,00, 0,00] | 0,001 | yes |
| MODBUS4J | quantity=32 | [0,00, 0,00] | 0,001 | yes |
| MYMODBUS_FFM_VT | quantity=1 | [0,02, 0,01] | 0,294 | **NO — unstable** |
| MYMODBUS_FFM_VT | quantity=32 | [0,01, 0,02] | 0,186 | **NO — unstable** |
| MYMODBUS_FFM_PT | quantity=1 | [0,01, 0,01] | 0,009 | yes |
| MYMODBUS_FFM_PT | quantity=32 | [0,01, 0,01] | 0,055 | yes |
| J2MOD | quantity=1 | [52,83, 53,76] | 0,012 | yes |
| J2MOD | quantity=32 | [74,87, 63,42] | 0,117 | **NO — unstable** |
| MODBUS4J | quantity=1 | [50125,21, 50146,62] | 0,000 | yes |
| MODBUS4J | quantity=32 | [50152,73, 50141,70] | 0,000 | yes |
| MYMODBUS_FFM_VT | quantity=1 | [56,26, 60,16] | 0,047 | yes |
| MYMODBUS_FFM_VT | quantity=32 | [70,50, 60,84] | 0,104 | **NO — unstable** |
| MYMODBUS_FFM_PT | quantity=1 | [70,70, 64,58] | 0,064 | yes |
| MYMODBUS_FFM_PT | quantity=32 | [70,29, 74,99] | 0,046 | yes |

---

## 3. Concurrent Read Performance

![CrossLibraryReadConcurrentBenchmark — Latency Distribution](charts/crosslibraryreadconcurrentbenchmark_boxplot.png)

### 3.1 Latency Distribution

| Impl | Params | n | p50 | p95 | p99 | p99.9 | Mean ± StdDev | Unit |
|---|---|---:|---:|---:|---:|---:|---|---|
| J2MOD | quantity=1 | 20 | 0,03 | 0,03 | 0,03 | 0,03 | 0,03 ± 0,00 | ops/us |
| J2MOD | quantity=32 | 20 | 0,02 | 0,03 | 0,03 | 0,03 | 0,02 ± 0,01 | ops/us |
| J2MOD | quantity=125 | 20 | 0,02 | 0,02 | 0,02 | 0,02 | 0,02 ± 0,01 | ops/us |
| MODBUS4J | quantity=1 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 ± 0,00 | ops/us |
| MODBUS4J | quantity=32 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 ± 0,00 | ops/us |
| MODBUS4J | quantity=125 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 ± 0,00 | ops/us |
| MYMODBUS_FFM_VT | quantity=1 | 20 | 0,03 | 0,03 | 0,03 | 0,03 | 0,03 ± 0,00 | ops/us |
| MYMODBUS_FFM_VT | quantity=32 | 20 | 0,03 | 0,03 | 0,03 | 0,03 | 0,03 ± 0,00 | ops/us |
| MYMODBUS_FFM_VT | quantity=125 | 20 | 0,02 | 0,03 | 0,03 | 0,03 | 0,02 ± 0,01 | ops/us |
| MYMODBUS_FFM_PT | quantity=1 | 20 | 0,02 | 0,03 | 0,03 | 0,03 | 0,02 ± 0,00 | ops/us |
| MYMODBUS_FFM_PT | quantity=32 | 11 | 0,01 | 0,02 | 0,02 | 0,02 | 0,01 ± 0,01 | ops/us |
| MYMODBUS_FFM_PT | quantity=125 | 20 | 0,02 | 0,02 | 0,02 | 0,02 | 0,02 ± 0,00 | ops/us |
| J2MOD | quantity=1 | 1.732.124 | 110,21 | 274,43 | 445,44 | 691,20 | 138,41 ± 74,63 | us/op |
| J2MOD | quantity=32 | 1.651.601 | 119,30 | 282,62 | 411,65 | 700,42 | 145,16 ± 71,42 | us/op |
| J2MOD | quantity=125 | 1.046.598 | 151,30 | 359,94 | 476,16 | 1194,81 | 183,25 ± 115,52 | us/op |
| MODBUS4J | quantity=1 | 4.742 | 50135,04 | 50266,11 | 50331,65 | 50709,86 | 50106,78 ± 227,87 | us/op |
| MODBUS4J | quantity=32 | 4.741 | 50135,04 | 50266,11 | 50331,65 | 50855,94 | 50097,61 ± 725,27 | us/op |
| MODBUS4J | quantity=125 | 4.746 | 50135,04 | 50266,11 | 50331,65 | 50790,40 | 50099,30 ± 733,58 | us/op |
| MYMODBUS_FFM_VT | quantity=1 | 1.700.557 | 111,49 | 283,65 | 427,52 | 686,08 | 140,98 ± 79,64 | us/op |
| MYMODBUS_FFM_VT | quantity=32 | 1.646.195 | 123,01 | 279,55 | 392,70 | 655,36 | 145,63 ± 69,45 | us/op |
| MYMODBUS_FFM_VT | quantity=125 | 1.078.129 | 155,14 | 336,90 | 447,49 | 699,39 | 177,88 ± 75,21 | us/op |
| MYMODBUS_FFM_PT | quantity=1 | 1.339.254 | 118,02 | 302,59 | 481,79 | 704,51 | 152,16 ± 81,93 | us/op |
| MYMODBUS_FFM_PT | quantity=32 | 1.564.520 | 127,74 | 294,40 | 429,57 | 698,86 | 153,23 ± 75,08 | us/op |
| MYMODBUS_FFM_PT | quantity=125 | 1.406.162 | 152,32 | 317,44 | 415,23 | 657,41 | 170,47 ± 63,32 | us/op |

### 3.2 Statistical Comparison

| Params | J2MOD (mean) | MODBUS4J (mean) | Diff% | Welch p | MW p | Cohen's d | Cliff's δ | Sig? | Agree? |
|---|---:|---:|---:|---:|---:|---:|---:|---|---|
| quantity=1 | 138,41 | 50106,78 | +36101,1% | 0,00e+00 | 0,00e+00 | -662,090 (large) | -1,000 (large) | **YES** | yes |
| quantity=1 | 138,41 | 140,98 | +1,9% | 1,13e-04 | 2,40e-11 | -0,033 (negligible) | -0,024 (negligible) | **YES** | yes |
| quantity=1 | 138,41 | 152,16 | +9,9% | 4,69e-130 | 0,00e+00 | -0,176 (negligible) | -0,186 (small) | **YES** | yes |
| quantity=1 | 50106,78 | 140,98 | -99,7% | 0,00e+00 | 0,00e+00 | 621,251 (large) | 1,000 (large) | **YES** | yes |
| quantity=1 | 50106,78 | 152,16 | -99,7% | 0,00e+00 | 0,00e+00 | 602,633 (large) | 1,000 (large) | **YES** | yes |
| quantity=1 | 140,98 | 152,16 | +7,9% | 3,03e-88 | 0,00e+00 | -0,139 (negligible) | -0,157 (small) | **YES** | yes |
| quantity=125 | 183,25 | 50099,30 | +27239,5% | 0,00e+00 | 0,00e+00 | -398,210 (large) | -1,000 (large) | **YES** | yes |
| quantity=125 | 183,25 | 177,88 | -2,9% | 2,94e-22 | 4,76e-40 | 0,055 (negligible) | -0,048 (negligible) | **YES** | yes |
| quantity=125 | 183,25 | 170,47 | -7,0% | 1,90e-116 | 8,15e-11 | 0,143 (negligible) | -0,024 (negligible) | **YES** | yes |
| quantity=125 | 50099,30 | 177,88 | -99,6% | 0,00e+00 | 0,00e+00 | 558,513 (large) | 1,000 (large) | **YES** | yes |
| quantity=125 | 50099,30 | 170,47 | -99,7% | 0,00e+00 | 0,00e+00 | 655,238 (large) | 1,000 (large) | **YES** | yes |
| quantity=125 | 177,88 | 170,47 | -4,2% | 1,41e-66 | 1,37e-32 | 0,108 (negligible) | 0,043 (negligible) | **YES** | yes |
| quantity=32 | 145,16 | 50097,61 | +34411,1% | 0,00e+00 | 0,00e+00 | -615,277 (large) | -1,000 (large) | **YES** | yes |
| quantity=32 | 145,16 | 145,63 | +0,3% | 9,91e-01 | 1,21e-118 | -0,007 (negligible) | -0,085 (negligible) | **YES** | **NO** |
| quantity=32 | 145,16 | 153,23 | +5,6% | 9,56e-67 | 0,00e+00 | -0,110 (negligible) | -0,211 (small) | **YES** | yes |
| quantity=32 | 50097,61 | 145,63 | -99,7% | 0,00e+00 | 0,00e+00 | 628,351 (large) | 1,000 (large) | **YES** | yes |
| quantity=32 | 50097,61 | 153,23 | -99,7% | 0,00e+00 | 0,00e+00 | 588,218 (large) | 1,000 (large) | **YES** | yes |
| quantity=32 | 145,63 | 153,23 | +5,2% | 7,58e-71 | 1,73e-293 | -0,105 (negligible) | -0,134 (negligible) | **YES** | yes |

*Adjusted α (Bonferroni) = 0,0010*

![CrossLibraryReadConcurrentBenchmark — p99 Comparison](charts/crosslibraryreadconcurrentbenchmark_p99_bars.png)

### 3.3 Percentile Analysis (Bootstrap CIs)

| Impl | Params | Percentile | Value | 95% CI Low | 95% CI High |
|---|---|---|---:|---:|---:|
| J2MOD | quantity=1 | p50 | 0,03 | 0,03 | 0,03 |
| J2MOD | quantity=1 | p95 | 0,03 | 0,03 | 0,03 |
| J2MOD | quantity=1 | p99 | 0,03 | 0,03 | 0,03 |
| J2MOD | quantity=1 | p99.9 | 0,03 | 0,03 | 0,03 |
| J2MOD | quantity=32 | p50 | 0,02 | 0,02 | 0,03 |
| J2MOD | quantity=32 | p95 | 0,03 | 0,03 | 0,03 |
| J2MOD | quantity=32 | p99 | 0,03 | 0,03 | 0,03 |
| J2MOD | quantity=32 | p99.9 | 0,03 | 0,03 | 0,03 |
| J2MOD | quantity=125 | p50 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=125 | p95 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=125 | p99 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=125 | p99.9 | 0,02 | 0,02 | 0,02 |
| MODBUS4J | quantity=1 | p50 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=1 | p95 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=1 | p99 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=1 | p99.9 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=32 | p50 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=32 | p95 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=32 | p99 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=32 | p99.9 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=125 | p50 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=125 | p95 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=125 | p99 | 0,00 | 0,00 | 0,00 |
| MODBUS4J | quantity=125 | p99.9 | 0,00 | 0,00 | 0,00 |
| MYMODBUS_FFM_VT | quantity=1 | p50 | 0,03 | 0,03 | 0,03 |
| MYMODBUS_FFM_VT | quantity=1 | p95 | 0,03 | 0,03 | 0,03 |
| MYMODBUS_FFM_VT | quantity=1 | p99 | 0,03 | 0,03 | 0,03 |
| MYMODBUS_FFM_VT | quantity=1 | p99.9 | 0,03 | 0,03 | 0,03 |
| MYMODBUS_FFM_VT | quantity=32 | p50 | 0,03 | 0,03 | 0,03 |
| MYMODBUS_FFM_VT | quantity=32 | p95 | 0,03 | 0,03 | 0,03 |
| MYMODBUS_FFM_VT | quantity=32 | p99 | 0,03 | 0,03 | 0,03 |
| MYMODBUS_FFM_VT | quantity=32 | p99.9 | 0,03 | 0,03 | 0,03 |
| MYMODBUS_FFM_VT | quantity=125 | p50 | 0,02 | 0,01 | 0,02 |
| MYMODBUS_FFM_VT | quantity=125 | p95 | 0,03 | 0,02 | 0,03 |
| MYMODBUS_FFM_VT | quantity=125 | p99 | 0,03 | 0,02 | 0,03 |
| MYMODBUS_FFM_VT | quantity=125 | p99.9 | 0,03 | 0,02 | 0,03 |
| MYMODBUS_FFM_PT | quantity=1 | p50 | 0,02 | 0,02 | 0,03 |
| MYMODBUS_FFM_PT | quantity=1 | p95 | 0,03 | 0,03 | 0,03 |
| MYMODBUS_FFM_PT | quantity=1 | p99 | 0,03 | 0,03 | 0,03 |
| MYMODBUS_FFM_PT | quantity=1 | p99.9 | 0,03 | 0,03 | 0,03 |
| MYMODBUS_FFM_PT | quantity=32 | p50 | 0,01 | 0,01 | 0,01 |
| MYMODBUS_FFM_PT | quantity=32 | p95 | 0,02 | 0,01 | 0,02 |
| MYMODBUS_FFM_PT | quantity=32 | p99 | 0,02 | 0,01 | 0,02 |
| MYMODBUS_FFM_PT | quantity=32 | p99.9 | 0,02 | 0,01 | 0,02 |
| MYMODBUS_FFM_PT | quantity=125 | p50 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=125 | p95 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=125 | p99 | 0,02 | 0,02 | 0,02 |
| MYMODBUS_FFM_PT | quantity=125 | p99.9 | 0,02 | 0,02 | 0,02 |
| J2MOD | quantity=1 | p50 | 110,21 | 109,95 | 110,34 |
| J2MOD | quantity=1 | p95 | 274,43 | 273,41 | 279,04 |
| J2MOD | quantity=1 | p99 | 445,44 | 438,78 | 460,29 |
| J2MOD | quantity=1 | p99.9 | 691,20 | 669,70 | 723,97 |
| J2MOD | quantity=32 | p50 | 119,30 | 119,04 | 119,42 |
| J2MOD | quantity=32 | p95 | 282,62 | 282,11 | 286,21 |
| J2MOD | quantity=32 | p99 | 411,65 | 402,94 | 418,82 |
| J2MOD | quantity=32 | p99.9 | 700,42 | 628,73 | 726,02 |
| J2MOD | quantity=125 | p50 | 151,30 | 151,04 | 151,55 |
| J2MOD | quantity=125 | p95 | 359,94 | 359,94 | 364,03 |
| J2MOD | quantity=125 | p99 | 476,16 | 472,58 | 489,47 |
| J2MOD | quantity=125 | p99.9 | 1194,81 | 1060,86 | 1622,02 |
| MODBUS4J | quantity=1 | p50 | 50135,04 | 50135,04 | 50135,04 |
| MODBUS4J | quantity=1 | p95 | 50266,11 | 50200,58 | 50266,11 |
| MODBUS4J | quantity=1 | p99 | 50331,65 | 50331,65 | 50331,65 |
| MODBUS4J | quantity=1 | p99.9 | 50709,86 | 50545,10 | 51249,15 |
| MODBUS4J | quantity=32 | p50 | 50135,04 | 50135,04 | 50135,04 |
| MODBUS4J | quantity=32 | p95 | 50266,11 | 50200,58 | 50266,11 |
| MODBUS4J | quantity=32 | p99 | 50331,65 | 50331,65 | 50331,65 |
| MODBUS4J | quantity=32 | p99.9 | 50855,94 | 50496,54 | 50987,01 |
| MODBUS4J | quantity=125 | p50 | 50135,04 | 50135,04 | 50135,04 |
| MODBUS4J | quantity=125 | p95 | 50266,11 | 50266,11 | 50266,11 |
| MODBUS4J | quantity=125 | p99 | 50331,65 | 50331,65 | 50331,65 |
| MODBUS4J | quantity=125 | p99.9 | 50790,40 | 50512,46 | 50987,01 |
| MYMODBUS_FFM_VT | quantity=1 | p50 | 111,49 | 111,36 | 111,74 |
| MYMODBUS_FFM_VT | quantity=1 | p95 | 283,65 | 280,58 | 284,16 |
| MYMODBUS_FFM_VT | quantity=1 | p99 | 427,52 | 412,66 | 433,66 |
| MYMODBUS_FFM_VT | quantity=1 | p99.9 | 686,08 | 643,07 | 754,69 |
| MYMODBUS_FFM_VT | quantity=32 | p50 | 123,01 | 122,75 | 123,26 |
| MYMODBUS_FFM_VT | quantity=32 | p95 | 279,55 | 278,02 | 282,11 |
| MYMODBUS_FFM_VT | quantity=32 | p99 | 392,70 | 386,05 | 402,94 |
| MYMODBUS_FFM_VT | quantity=32 | p99.9 | 655,36 | 626,68 | 706,55 |
| MYMODBUS_FFM_VT | quantity=125 | p50 | 155,14 | 154,88 | 155,39 |
| MYMODBUS_FFM_VT | quantity=125 | p95 | 336,90 | 333,82 | 339,94 |
| MYMODBUS_FFM_VT | quantity=125 | p99 | 447,49 | 444,42 | 459,26 |
| MYMODBUS_FFM_VT | quantity=125 | p99.9 | 699,39 | 685,06 | 781,31 |
| MYMODBUS_FFM_PT | quantity=1 | p50 | 118,02 | 117,50 | 118,02 |
| MYMODBUS_FFM_PT | quantity=1 | p95 | 302,59 | 295,91 | 300,54 |
| MYMODBUS_FFM_PT | quantity=1 | p99 | 481,79 | 462,84 | 484,35 |
| MYMODBUS_FFM_PT | quantity=1 | p99.9 | 704,51 | 638,97 | 726,02 |
| MYMODBUS_FFM_PT | quantity=32 | p50 | 127,74 | 127,62 | 128,00 |
| MYMODBUS_FFM_PT | quantity=32 | p95 | 294,40 | 292,86 | 296,45 |
| MYMODBUS_FFM_PT | quantity=32 | p99 | 429,57 | 420,35 | 441,33 |
| MYMODBUS_FFM_PT | quantity=32 | p99.9 | 698,86 | 660,48 | 733,18 |
| MYMODBUS_FFM_PT | quantity=125 | p50 | 152,32 | 151,81 | 152,32 |
| MYMODBUS_FFM_PT | quantity=125 | p95 | 317,44 | 314,88 | 317,95 |
| MYMODBUS_FFM_PT | quantity=125 | p99 | 415,23 | 413,18 | 427,01 |
| MYMODBUS_FFM_PT | quantity=125 | p99.9 | 657,41 | 627,71 | 681,98 |

![CrossLibraryReadConcurrentBenchmark — Payload Scaling](charts/crosslibraryreadconcurrentbenchmark_scaling.png)

### 3.4 Payload Scaling

See scaling chart above for p50 latency vs payload size per implementation.

### 3.5 Cross-Fork Consistency

| Impl | Params | Fork Means | CV | Consistent? |
|---|---|---|---:|---|
| J2MOD | quantity=1 | [0,03, 0,03] | 0,016 | yes |
| J2MOD | quantity=32 | [0,02, 0,02] | 0,068 | yes |
| J2MOD | quantity=125 | [0,02, 0,02] | 0,052 | yes |
| MODBUS4J | quantity=1 | [0,00, 0,00] | 0,001 | yes |
| MODBUS4J | quantity=32 | [0,00, 0,00] | 0,001 | yes |
| MODBUS4J | quantity=125 | [0,00, 0,00] | 0,001 | yes |
| MYMODBUS_FFM_VT | quantity=1 | [0,03, 0,03] | 0,002 | yes |
| MYMODBUS_FFM_VT | quantity=32 | [0,03, 0,03] | 0,004 | yes |
| MYMODBUS_FFM_VT | quantity=125 | [0,02, 0,01] | 0,477 | **NO — unstable** |
| MYMODBUS_FFM_PT | quantity=1 | [0,02, 0,02] | 0,016 | yes |
| MYMODBUS_FFM_PT | quantity=32 | [0,02, 0,01] | 0,637 | **NO — unstable** |
| MYMODBUS_FFM_PT | quantity=125 | [0,02, 0,02] | 0,243 | **NO — unstable** |
| J2MOD | quantity=1 | [138,38, 138,44] | 0,000 | yes |
| J2MOD | quantity=32 | [143,37, 147,01] | 0,018 | yes |
| J2MOD | quantity=125 | [229,18, 163,58] | 0,236 | **NO — unstable** |
| MODBUS4J | quantity=1 | [50105,56, 50108,00] | 0,000 | yes |
| MODBUS4J | quantity=32 | [50090,71, 50104,51] | 0,000 | yes |
| MODBUS4J | quantity=125 | [50112,99, 50085,59] | 0,000 | yes |
| MYMODBUS_FFM_VT | quantity=1 | [140,24, 141,72] | 0,007 | yes |
| MYMODBUS_FFM_VT | quantity=32 | [146,70, 144,58] | 0,010 | yes |
| MYMODBUS_FFM_VT | quantity=125 | [173,38, 185,93] | 0,049 | yes |
| MYMODBUS_FFM_PT | quantity=1 | [154,06, 150,86] | 0,015 | yes |
| MYMODBUS_FFM_PT | quantity=32 | [155,92, 150,63] | 0,024 | yes |
| MYMODBUS_FFM_PT | quantity=125 | [171,24, 169,72] | 0,006 | yes |

---

## 4. Internal Overhead — mymodbus (VT vs PLATFORM)

![Internal Overhead — VT vs PLATFORM](charts/internal_overhead_bars.png)

### 4.1 Latency by Configuration

| Mode | Sessions | Qty | n | Mean | Median | p99 | StdDev | Unit |
|---|---|---|---:|---:|---:|---:|---:|---|
| VT | 1 | 1 | 7 | 13,13 | 13,23 | 13,40 | 0,26 | ops/us |
| VT | 8 | 1 | 7 | 13,10 | 13,18 | 13,31 | 0,29 | ops/us |
| VT | 32 | 1 | 7 | 12,28 | 12,18 | 13,14 | 0,39 | ops/us |
| VT | 1 | 64 | 7 | 12,22 | 12,21 | 12,50 | 0,18 | ops/us |
| VT | 8 | 64 | 7 | 11,99 | 11,96 | 12,43 | 0,22 | ops/us |
| VT | 32 | 64 | 7 | 10,95 | 11,05 | 11,33 | 0,33 | ops/us |
| VT | 1 | 300 | 7 | 3,43 | 3,45 | 3,50 | 0,08 | ops/us |
| VT | 8 | 300 | 7 | 3,36 | 3,40 | 3,46 | 0,09 | ops/us |
| VT | 32 | 300 | 7 | 3,18 | 3,22 | 3,28 | 0,11 | ops/us |
| PLATFORM | 1 | 1 | 7 | 0,21 | 0,21 | 0,23 | 0,02 | ops/us |
| PLATFORM | 8 | 1 | 7 | 0,17 | 0,16 | 0,22 | 0,03 | ops/us |
| PLATFORM | 32 | 1 | 7 | 0,12 | 0,13 | 0,14 | 0,03 | ops/us |
| PLATFORM | 1 | 64 | 7 | 0,22 | 0,21 | 0,24 | 0,01 | ops/us |
| PLATFORM | 8 | 64 | 7 | 0,15 | 0,14 | 0,18 | 0,02 | ops/us |
| PLATFORM | 32 | 64 | 7 | 0,13 | 0,13 | 0,14 | 0,01 | ops/us |
| PLATFORM | 1 | 300 | 7 | 0,07 | 0,07 | 0,08 | 0,00 | ops/us |
| PLATFORM | 8 | 300 | 7 | 0,05 | 0,05 | 0,06 | 0,00 | ops/us |
| PLATFORM | 32 | 300 | 7 | 0,03 | 0,03 | 0,05 | 0,01 | ops/us |

### 4.2 VT vs PLATFORM Comparison

| Params | VT (mean) | PLATFORM (mean) | Diff% | Welch p | MW p | Cohen's d | Sig? |
|---|---:|---:|---:|---:|---:|---:|---|
| qty=300, sessions=32 | 3,18 | 0,03 | -98,9% | 2,56e-10 | 1,75e-03 | 41,283 (large) | **YES** |
| qty=300, sessions=1 | 3,43 | 0,07 | -98,0% | 3,68e-11 | 1,75e-03 | 57,849 (large) | **YES** |
| qty=64, sessions=8 | 11,99 | 0,15 | -98,8% | 6,11e-12 | 1,75e-03 | 74,935 (large) | **YES** |
| qty=1, sessions=1 | 13,13 | 0,21 | -98,4% | 1,12e-11 | 1,75e-03 | 69,627 (large) | **YES** |
| qty=300, sessions=8 | 3,36 | 0,05 | -98,4% | 6,95e-11 | 1,75e-03 | 52,952 (large) | **YES** |
| qty=1, sessions=8 | 13,10 | 0,17 | -98,7% | 1,55e-11 | 1,75e-03 | 63,203 (large) | **YES** |
| qty=64, sessions=32 | 10,95 | 0,13 | -98,8% | 1,45e-10 | 1,75e-03 | 46,557 (large) | **YES** |
| qty=64, sessions=1 | 12,22 | 0,22 | -98,2% | 1,94e-12 | 1,75e-03 | 94,083 (large) | **YES** |
| qty=1, sessions=32 | 12,28 | 0,12 | -99,0% | 1,92e-10 | 1,75e-03 | 43,769 (large) | **YES** |

---

## Appendix A: Raw Data Summary

| Benchmark | Params | Samples | Mean | Median | StdDev | Min | Max | Normal? |
|---|---|---:|---:|---:|---:|---:|---:|---|
| CrossLibraryReadBenchmark | impl=J2MOD, quantity=1 | 20 | 0,02 | 0,02 | 0,00 | 0,02 | 0,02 | yes |
| CrossLibraryReadBenchmark | impl=J2MOD, quantity=32 | 20 | 0,02 | 0,02 | 0,01 | 0,00 | 0,02 | no (p=9,63e-03) |
| CrossLibraryReadBenchmark | impl=J2MOD, quantity=125 | 20 | 0,02 | 0,02 | 0,00 | 0,01 | 0,02 | no (p=4,41e-02) |
| CrossLibraryReadBenchmark | impl=MODBUS4J, quantity=1 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 | no (p=6,65e-03) |
| CrossLibraryReadBenchmark | impl=MODBUS4J, quantity=32 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 | yes |
| CrossLibraryReadBenchmark | impl=MODBUS4J, quantity=125 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 | yes |
| CrossLibraryReadBenchmark | impl=MYMODBUS_FFM_VT, quantity=1 | 20 | 0,02 | 0,02 | 0,00 | 0,02 | 0,03 | yes |
| CrossLibraryReadBenchmark | impl=MYMODBUS_FFM_VT, quantity=32 | 20 | 0,02 | 0,02 | 0,00 | 0,01 | 0,02 | no (p=5,67e-03) |
| CrossLibraryReadBenchmark | impl=MYMODBUS_FFM_VT, quantity=125 | 20 | 0,02 | 0,02 | 0,00 | 0,01 | 0,02 | yes |
| CrossLibraryReadBenchmark | impl=MYMODBUS_FFM_PT, quantity=1 | 20 | 0,02 | 0,02 | 0,00 | 0,01 | 0,02 | yes |
| CrossLibraryReadBenchmark | impl=MYMODBUS_FFM_PT, quantity=32 | 20 | 0,02 | 0,02 | 0,00 | 0,02 | 0,02 | yes |
| CrossLibraryReadBenchmark | impl=MYMODBUS_FFM_PT, quantity=125 | 20 | 0,01 | 0,01 | 0,00 | 0,00 | 0,02 | yes |
| CrossLibraryReadConcurrentBenchmark | impl=J2MOD, quantity=1 | 20 | 0,03 | 0,03 | 0,00 | 0,03 | 0,03 | yes |
| CrossLibraryReadConcurrentBenchmark | impl=J2MOD, quantity=32 | 20 | 0,02 | 0,02 | 0,01 | 0,01 | 0,03 | yes |
| CrossLibraryReadConcurrentBenchmark | impl=J2MOD, quantity=125 | 20 | 0,02 | 0,02 | 0,01 | 0,01 | 0,02 | yes |
| CrossLibraryReadConcurrentBenchmark | impl=MODBUS4J, quantity=1 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 | yes |
| CrossLibraryReadConcurrentBenchmark | impl=MODBUS4J, quantity=32 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 | no (p=1,31e-02) |
| CrossLibraryReadConcurrentBenchmark | impl=MODBUS4J, quantity=125 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 | no (p=7,13e-04) |
| CrossLibraryReadConcurrentBenchmark | impl=MYMODBUS_FFM_VT, quantity=1 | 20 | 0,03 | 0,03 | 0,00 | 0,02 | 0,03 | yes |
| CrossLibraryReadConcurrentBenchmark | impl=MYMODBUS_FFM_VT, quantity=32 | 20 | 0,03 | 0,03 | 0,00 | 0,02 | 0,03 | yes |
| CrossLibraryReadConcurrentBenchmark | impl=MYMODBUS_FFM_VT, quantity=125 | 20 | 0,02 | 0,02 | 0,01 | 0,01 | 0,03 | no (p=4,08e-02) |
| CrossLibraryReadConcurrentBenchmark | impl=MYMODBUS_FFM_PT, quantity=1 | 20 | 0,02 | 0,02 | 0,00 | 0,02 | 0,03 | yes |
| CrossLibraryReadConcurrentBenchmark | impl=MYMODBUS_FFM_PT, quantity=32 | 11 | 0,01 | 0,01 | 0,01 | 0,00 | 0,02 | yes |
| CrossLibraryReadConcurrentBenchmark | impl=MYMODBUS_FFM_PT, quantity=125 | 20 | 0,02 | 0,02 | 0,00 | 0,01 | 0,02 | yes |
| CrossLibraryWriteBenchmark | impl=J2MOD, quantity=1 | 19 | 0,02 | 0,02 | 0,00 | 0,02 | 0,02 | yes |
| CrossLibraryWriteBenchmark | impl=J2MOD, quantity=32 | 20 | 0,02 | 0,02 | 0,00 | 0,01 | 0,02 | yes |
| CrossLibraryWriteBenchmark | impl=MODBUS4J, quantity=1 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 | yes |
| CrossLibraryWriteBenchmark | impl=MODBUS4J, quantity=32 | 20 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 | yes |
| CrossLibraryWriteBenchmark | impl=MYMODBUS_FFM_VT, quantity=1 | 20 | 0,02 | 0,02 | 0,01 | 0,00 | 0,02 | no (p=3,12e-03) |
| CrossLibraryWriteBenchmark | impl=MYMODBUS_FFM_VT, quantity=32 | 20 | 0,01 | 0,02 | 0,00 | 0,00 | 0,02 | no (p=2,41e-02) |
| CrossLibraryWriteBenchmark | impl=MYMODBUS_FFM_PT, quantity=1 | 20 | 0,01 | 0,01 | 0,00 | 0,01 | 0,02 | yes |
| CrossLibraryWriteBenchmark | impl=MYMODBUS_FFM_PT, quantity=32 | 20 | 0,01 | 0,01 | 0,00 | 0,01 | 0,02 | yes |
| InternalOverheadBenchmark | mode=VT, qty=1, sessions=1 | 7 | 13,13 | 13,23 | 0,26 | 12,70 | 13,40 | yes |
| InternalOverheadBenchmark | mode=VT, qty=1, sessions=8 | 7 | 13,10 | 13,18 | 0,29 | 12,49 | 13,31 | yes |
| InternalOverheadBenchmark | mode=VT, qty=1, sessions=32 | 7 | 12,28 | 12,18 | 0,39 | 11,93 | 13,14 | yes |
| InternalOverheadBenchmark | mode=VT, qty=64, sessions=1 | 7 | 12,22 | 12,21 | 0,18 | 11,94 | 12,50 | yes |
| InternalOverheadBenchmark | mode=VT, qty=64, sessions=8 | 7 | 11,99 | 11,96 | 0,22 | 11,71 | 12,43 | yes |
| InternalOverheadBenchmark | mode=VT, qty=64, sessions=32 | 7 | 10,95 | 11,05 | 0,33 | 10,39 | 11,33 | yes |
| InternalOverheadBenchmark | mode=VT, qty=300, sessions=1 | 7 | 3,43 | 3,45 | 0,08 | 3,27 | 3,50 | yes |
| InternalOverheadBenchmark | mode=VT, qty=300, sessions=8 | 7 | 3,36 | 3,40 | 0,09 | 3,21 | 3,46 | yes |
| InternalOverheadBenchmark | mode=VT, qty=300, sessions=32 | 7 | 3,18 | 3,22 | 0,11 | 3,00 | 3,28 | yes |
| InternalOverheadBenchmark | mode=PLATFORM, qty=1, sessions=1 | 7 | 0,21 | 0,21 | 0,02 | 0,18 | 0,23 | yes |
| InternalOverheadBenchmark | mode=PLATFORM, qty=1, sessions=8 | 7 | 0,17 | 0,16 | 0,03 | 0,14 | 0,22 | yes |
| InternalOverheadBenchmark | mode=PLATFORM, qty=1, sessions=32 | 7 | 0,12 | 0,13 | 0,03 | 0,08 | 0,14 | yes |
| InternalOverheadBenchmark | mode=PLATFORM, qty=64, sessions=1 | 7 | 0,22 | 0,21 | 0,01 | 0,21 | 0,24 | yes |
| InternalOverheadBenchmark | mode=PLATFORM, qty=64, sessions=8 | 7 | 0,15 | 0,14 | 0,02 | 0,12 | 0,18 | yes |
| InternalOverheadBenchmark | mode=PLATFORM, qty=64, sessions=32 | 7 | 0,13 | 0,13 | 0,01 | 0,10 | 0,14 | yes |
| InternalOverheadBenchmark | mode=PLATFORM, qty=300, sessions=1 | 7 | 0,07 | 0,07 | 0,00 | 0,06 | 0,08 | yes |
| InternalOverheadBenchmark | mode=PLATFORM, qty=300, sessions=8 | 7 | 0,05 | 0,05 | 0,00 | 0,05 | 0,06 | yes |
| InternalOverheadBenchmark | mode=PLATFORM, qty=300, sessions=32 | 7 | 0,03 | 0,03 | 0,01 | 0,03 | 0,05 | yes |
| CrossLibraryReadBenchmark | impl=J2MOD, quantity=1 | 688.161 | 46,02 | 40,70 | 25,57 | 32,22 | 4050,94 | no (p=2,79e-10) |
| CrossLibraryReadBenchmark | impl=J2MOD, quantity=32 | 710.321 | 46,80 | 41,41 | 26,60 | 34,88 | 3424,26 | no (p=3,18e-10) |
| CrossLibraryReadBenchmark | impl=J2MOD, quantity=125 | 1.028.432 | 58,27 | 51,33 | 43,22 | 41,86 | 7897,09 | no (p=2,81e-10) |
| CrossLibraryReadBenchmark | impl=MODBUS4J, quantity=1 | 1.200 | 50130,45 | 50135,04 | 162,70 | 47710,21 | 51511,30 | no (p=9,56e-12) |
| CrossLibraryReadBenchmark | impl=MODBUS4J, quantity=32 | 1.201 | 50139,62 | 50200,58 | 1465,00 | 649,22 | 55705,60 | no (p=2,21e-11) |
| CrossLibraryReadBenchmark | impl=MODBUS4J, quantity=125 | 1.200 | 50147,82 | 50135,04 | 171,20 | 47316,99 | 50659,33 | no (p=7,59e-12) |
| CrossLibraryReadBenchmark | impl=MYMODBUS_FFM_VT, quantity=1 | 429.690 | 49,04 | 41,22 | 33,91 | 33,66 | 5922,82 | no (p=2,98e-10) |
| CrossLibraryReadBenchmark | impl=MYMODBUS_FFM_VT, quantity=32 | 795.195 | 51,12 | 44,22 | 36,56 | 34,82 | 12976,13 | no (p=2,57e-10) |
| CrossLibraryReadBenchmark | impl=MYMODBUS_FFM_VT, quantity=125 | 1.007.225 | 59,49 | 51,84 | 50,22 | 41,41 | 12877,82 | no (p=3,60e-10) |
| CrossLibraryReadBenchmark | impl=MYMODBUS_FFM_PT, quantity=1 | 940.809 | 63,69 | 49,15 | 51,22 | 36,93 | 7102,46 | no (p=2,83e-10) |
| CrossLibraryReadBenchmark | impl=MYMODBUS_FFM_PT, quantity=32 | 1.033.754 | 57,96 | 47,55 | 34,80 | 39,10 | 8249,34 | no (p=2,40e-10) |
| CrossLibraryReadBenchmark | impl=MYMODBUS_FFM_PT, quantity=125 | 953.122 | 62,87 | 53,12 | 30,59 | 44,48 | 3309,57 | no (p=2,63e-10) |
| CrossLibraryReadConcurrentBenchmark | impl=J2MOD, quantity=1 | 1.732.124 | 138,41 | 110,21 | 74,63 | 36,67 | 6119,42 | no (p=2,05e-10) |
| CrossLibraryReadConcurrentBenchmark | impl=J2MOD, quantity=32 | 1.651.601 | 145,16 | 119,30 | 71,42 | 40,32 | 4972,54 | no (p=1,90e-10) |
| CrossLibraryReadConcurrentBenchmark | impl=J2MOD, quantity=125 | 1.046.598 | 183,25 | 151,30 | 115,52 | 51,78 | 7544,83 | no (p=2,45e-10) |
| CrossLibraryReadConcurrentBenchmark | impl=MODBUS4J, quantity=1 | 4.742 | 50106,78 | 50135,04 | 227,87 | 41877,50 | 53542,91 | no (p=5,97e-11) |
| CrossLibraryReadConcurrentBenchmark | impl=MODBUS4J, quantity=32 | 4.741 | 50097,61 | 50135,04 | 725,27 | 1325,06 | 51249,15 | no (p=9,12e-11) |
| CrossLibraryReadConcurrentBenchmark | impl=MODBUS4J, quantity=125 | 4.746 | 50099,30 | 50135,04 | 733,58 | 976,90 | 51052,54 | no (p=5,06e-11) |
| CrossLibraryReadConcurrentBenchmark | impl=MYMODBUS_FFM_VT, quantity=1 | 1.700.557 | 140,98 | 111,49 | 79,64 | 37,25 | 6430,72 | no (p=1,95e-10) |
| CrossLibraryReadConcurrentBenchmark | impl=MYMODBUS_FFM_VT, quantity=32 | 1.646.195 | 145,63 | 123,01 | 69,45 | 40,77 | 7897,09 | no (p=2,13e-10) |
| CrossLibraryReadConcurrentBenchmark | impl=MYMODBUS_FFM_VT, quantity=125 | 1.078.129 | 177,88 | 155,14 | 75,21 | 49,86 | 7749,63 | no (p=2,30e-10) |
| CrossLibraryReadConcurrentBenchmark | impl=MYMODBUS_FFM_PT, quantity=1 | 1.339.254 | 152,16 | 118,02 | 81,93 | 45,12 | 3252,22 | no (p=1,76e-10) |
| CrossLibraryReadConcurrentBenchmark | impl=MYMODBUS_FFM_PT, quantity=32 | 1.564.520 | 153,23 | 127,74 | 75,08 | 47,42 | 7077,89 | no (p=2,42e-10) |
| CrossLibraryReadConcurrentBenchmark | impl=MYMODBUS_FFM_PT, quantity=125 | 1.406.162 | 170,47 | 152,32 | 63,32 | 56,58 | 5038,08 | no (p=2,16e-10) |
| CrossLibraryWriteBenchmark | impl=J2MOD, quantity=1 | 954.515 | 53,38 | 46,53 | 25,20 | 37,38 | 3792,90 | no (p=2,44e-10) |
| CrossLibraryWriteBenchmark | impl=J2MOD, quantity=32 | 872.650 | 68,67 | 56,06 | 56,51 | 41,92 | 7012,35 | no (p=2,46e-10) |
| CrossLibraryWriteBenchmark | impl=MODBUS4J, quantity=1 | 1.200 | 50135,91 | 50135,04 | 155,43 | 48234,50 | 51052,54 | no (p=1,76e-12) |
| CrossLibraryWriteBenchmark | impl=MODBUS4J, quantity=32 | 1.200 | 50147,22 | 50135,04 | 142,76 | 48758,78 | 50790,40 | no (p=5,95e-13) |
| CrossLibraryWriteBenchmark | impl=MYMODBUS_FFM_VT, quantity=1 | 1.030.522 | 58,14 | 50,69 | 30,58 | 37,89 | 6234,11 | no (p=2,16e-10) |
| CrossLibraryWriteBenchmark | impl=MYMODBUS_FFM_VT, quantity=32 | 917.509 | 65,31 | 57,22 | 28,50 | 41,79 | 4120,58 | no (p=2,01e-10) |
| CrossLibraryWriteBenchmark | impl=MYMODBUS_FFM_PT, quantity=1 | 887.665 | 67,50 | 55,68 | 34,99 | 42,11 | 3788,80 | no (p=2,16e-10) |
| CrossLibraryWriteBenchmark | impl=MYMODBUS_FFM_PT, quantity=32 | 825.750 | 72,57 | 61,63 | 34,40 | 46,02 | 3313,66 | no (p=1,76e-10) |

## Appendix B: All Pairwise Comparisons

| Benchmark | Params | A | B | Mean A | Mean B | Diff% | Welch p | MW p | Cohen's d | Cliff's δ | α_adj | Sig? |
|---|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---|
| CrossLibraryReadConcurrentBenchmark | quantity=1 | J2MOD | MODBUS4J | 138,41 | 50106,78 | +36101,1% | 0,00e+00 | 0,00e+00 | -662,090 | -1,000 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=1 | J2MOD | MYMODBUS_FFM_VT | 138,41 | 140,98 | +1,9% | 1,13e-04 | 2,40e-11 | -0,033 | -0,024 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=1 | J2MOD | MYMODBUS_FFM_PT | 138,41 | 152,16 | +9,9% | 4,69e-130 | 0,00e+00 | -0,176 | -0,186 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=1 | MODBUS4J | MYMODBUS_FFM_VT | 50106,78 | 140,98 | -99,7% | 0,00e+00 | 0,00e+00 | 621,251 | 1,000 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=1 | MODBUS4J | MYMODBUS_FFM_PT | 50106,78 | 152,16 | -99,7% | 0,00e+00 | 0,00e+00 | 602,633 | 1,000 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=1 | MYMODBUS_FFM_VT | MYMODBUS_FFM_PT | 140,98 | 152,16 | +7,9% | 3,03e-88 | 0,00e+00 | -0,139 | -0,157 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=125 | J2MOD | MODBUS4J | 58,27 | 50147,82 | +85965,4% | 0,00e+00 | 0,00e+00 | -1149,143 | -1,000 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=125 | J2MOD | MYMODBUS_FFM_VT | 58,27 | 59,49 | +2,1% | 3,45e-01 | 1,06e-14 | -0,026 | -0,028 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=125 | J2MOD | MYMODBUS_FFM_PT | 58,27 | 62,87 | +7,9% | 6,33e-33 | 0,00e+00 | -0,122 | -0,243 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=125 | MODBUS4J | MYMODBUS_FFM_VT | 50147,82 | 59,49 | -99,9% | 0,00e+00 | 0,00e+00 | 991,053 | 1,000 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=125 | MODBUS4J | MYMODBUS_FFM_PT | 50147,82 | 62,87 | -99,9% | 0,00e+00 | 0,00e+00 | 1606,872 | 1,000 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=125 | MYMODBUS_FFM_VT | MYMODBUS_FFM_PT | 59,49 | 62,87 | +5,7% | 7,71e-52 | 0,00e+00 | -0,081 | -0,217 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=1 | J2MOD | MODBUS4J | 46,02 | 50130,45 | +108836,0% | 0,00e+00 | 0,00e+00 | -1894,803 | -1,000 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=1 | J2MOD | MYMODBUS_FFM_VT | 46,02 | 49,04 | +6,6% | 1,10e-40 | 1,22e-74 | -0,104 | -0,067 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=1 | J2MOD | MYMODBUS_FFM_PT | 46,02 | 63,69 | +38,4% | 0,00e+00 | 0,00e+00 | -0,417 | -0,546 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=1 | MODBUS4J | MYMODBUS_FFM_VT | 50130,45 | 49,04 | -99,9% | 0,00e+00 | 0,00e+00 | 1433,782 | 1,000 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=1 | MODBUS4J | MYMODBUS_FFM_PT | 50130,45 | 63,69 | -99,9% | 0,00e+00 | 0,00e+00 | 971,855 | 1,000 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=1 | MYMODBUS_FFM_VT | MYMODBUS_FFM_PT | 49,04 | 63,69 | +29,9% | 0,00e+00 | 0,00e+00 | -0,315 | -0,463 | 0,0010 | YES |
| CrossLibraryWriteBenchmark | quantity=32 | J2MOD | MODBUS4J | 68,67 | 50147,22 | +72926,4% | 0,00e+00 | 0,00e+00 | -882,976 | -1,000 | 0,0010 | YES |
| CrossLibraryWriteBenchmark | quantity=32 | J2MOD | MYMODBUS_FFM_VT | 68,67 | 65,31 | -4,9% | 6,07e-34 | 8,26e-40 | 0,076 | -0,048 | 0,0010 | YES |
| CrossLibraryWriteBenchmark | quantity=32 | J2MOD | MYMODBUS_FFM_PT | 68,67 | 72,57 | +5,7% | 6,93e-29 | 0,00e+00 | -0,083 | -0,254 | 0,0010 | YES |
| CrossLibraryWriteBenchmark | quantity=32 | MODBUS4J | MYMODBUS_FFM_VT | 50147,22 | 65,31 | -99,9% | 0,00e+00 | 0,00e+00 | 1730,135 | 1,000 | 0,0010 | YES |
| CrossLibraryWriteBenchmark | quantity=32 | MODBUS4J | MYMODBUS_FFM_PT | 50147,22 | 72,57 | -99,9% | 0,00e+00 | 0,00e+00 | 1438,656 | 1,000 | 0,0010 | YES |
| CrossLibraryWriteBenchmark | quantity=32 | MYMODBUS_FFM_VT | MYMODBUS_FFM_PT | 65,31 | 72,57 | +11,1% | 3,98e-300 | 0,00e+00 | -0,231 | -0,221 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=125 | J2MOD | MODBUS4J | 183,25 | 50099,30 | +27239,5% | 0,00e+00 | 0,00e+00 | -398,210 | -1,000 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=125 | J2MOD | MYMODBUS_FFM_VT | 183,25 | 177,88 | -2,9% | 2,94e-22 | 4,76e-40 | 0,055 | -0,048 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=125 | J2MOD | MYMODBUS_FFM_PT | 183,25 | 170,47 | -7,0% | 1,90e-116 | 8,15e-11 | 0,143 | -0,024 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=125 | MODBUS4J | MYMODBUS_FFM_VT | 50099,30 | 177,88 | -99,6% | 0,00e+00 | 0,00e+00 | 558,513 | 1,000 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=125 | MODBUS4J | MYMODBUS_FFM_PT | 50099,30 | 170,47 | -99,7% | 0,00e+00 | 0,00e+00 | 655,238 | 1,000 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=125 | MYMODBUS_FFM_VT | MYMODBUS_FFM_PT | 177,88 | 170,47 | -4,2% | 1,41e-66 | 1,37e-32 | 0,108 | 0,043 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=32 | J2MOD | MODBUS4J | 46,80 | 50139,62 | +107026,3% | 0,00e+00 | 0,00e+00 | -761,604 | -1,000 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=32 | J2MOD | MYMODBUS_FFM_VT | 46,80 | 51,12 | +9,2% | 1,02e-125 | 0,00e+00 | -0,134 | -0,266 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=32 | J2MOD | MYMODBUS_FFM_PT | 46,80 | 57,96 | +23,8% | 0,00e+00 | 0,00e+00 | -0,352 | -0,569 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=32 | MODBUS4J | MYMODBUS_FFM_VT | 50139,62 | 51,12 | -99,9% | 0,00e+00 | 0,00e+00 | 741,064 | 1,000 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=32 | MODBUS4J | MYMODBUS_FFM_PT | 50139,62 | 57,96 | -99,9% | 0,00e+00 | 0,00e+00 | 823,551 | 1,000 | 0,0010 | YES |
| CrossLibraryReadBenchmark | quantity=32 | MYMODBUS_FFM_VT | MYMODBUS_FFM_PT | 51,12 | 57,96 | +13,4% | 9,57e-263 | 0,00e+00 | -0,192 | -0,344 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=32 | J2MOD | MODBUS4J | 145,16 | 50097,61 | +34411,1% | 0,00e+00 | 0,00e+00 | -615,277 | -1,000 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=32 | J2MOD | MYMODBUS_FFM_VT | 145,16 | 145,63 | +0,3% | 9,91e-01 | 1,21e-118 | -0,007 | -0,085 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=32 | J2MOD | MYMODBUS_FFM_PT | 145,16 | 153,23 | +5,6% | 9,56e-67 | 0,00e+00 | -0,110 | -0,211 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=32 | MODBUS4J | MYMODBUS_FFM_VT | 50097,61 | 145,63 | -99,7% | 0,00e+00 | 0,00e+00 | 628,351 | 1,000 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=32 | MODBUS4J | MYMODBUS_FFM_PT | 50097,61 | 153,23 | -99,7% | 0,00e+00 | 0,00e+00 | 588,218 | 1,000 | 0,0010 | YES |
| CrossLibraryReadConcurrentBenchmark | quantity=32 | MYMODBUS_FFM_VT | MYMODBUS_FFM_PT | 145,63 | 153,23 | +5,2% | 7,58e-71 | 1,73e-293 | -0,105 | -0,134 | 0,0010 | YES |
| CrossLibraryWriteBenchmark | quantity=1 | J2MOD | MODBUS4J | 53,38 | 50135,91 | +93830,5% | 0,00e+00 | 0,00e+00 | -1942,645 | -1,000 | 0,0010 | YES |
| CrossLibraryWriteBenchmark | quantity=1 | J2MOD | MYMODBUS_FFM_VT | 53,38 | 58,14 | +8,9% | 1,83e-145 | 0,00e+00 | -0,170 | -0,266 | 0,0010 | YES |
| CrossLibraryWriteBenchmark | quantity=1 | J2MOD | MYMODBUS_FFM_PT | 53,38 | 67,50 | +26,5% | 0,00e+00 | 0,00e+00 | -0,466 | -0,541 | 0,0010 | YES |
| CrossLibraryWriteBenchmark | quantity=1 | MODBUS4J | MYMODBUS_FFM_VT | 50135,91 | 58,14 | -99,9% | 0,00e+00 | 0,00e+00 | 1614,369 | 1,000 | 0,0010 | YES |
| CrossLibraryWriteBenchmark | quantity=1 | MODBUS4J | MYMODBUS_FFM_PT | 50135,91 | 67,50 | -99,9% | 0,00e+00 | 0,00e+00 | 1413,356 | 1,000 | 0,0010 | YES |
| CrossLibraryWriteBenchmark | quantity=1 | MYMODBUS_FFM_VT | MYMODBUS_FFM_PT | 58,14 | 67,50 | +16,1% | 0,00e+00 | 0,00e+00 | -0,286 | -0,308 | 0,0010 | YES |
| InternalOverheadBenchmark | qty=300, sessions=32 | VT | PLATFORM | 3,18 | 0,03 | -98,9% | 2,56e-10 | 1,75e-03 | 41,283 | 1,000 | 0,0056 | YES |
| InternalOverheadBenchmark | qty=300, sessions=1 | VT | PLATFORM | 3,43 | 0,07 | -98,0% | 3,68e-11 | 1,75e-03 | 57,849 | 1,000 | 0,0056 | YES |
| InternalOverheadBenchmark | qty=64, sessions=8 | VT | PLATFORM | 11,99 | 0,15 | -98,8% | 6,11e-12 | 1,75e-03 | 74,935 | 1,000 | 0,0056 | YES |
| InternalOverheadBenchmark | qty=1, sessions=1 | VT | PLATFORM | 13,13 | 0,21 | -98,4% | 1,12e-11 | 1,75e-03 | 69,627 | 1,000 | 0,0056 | YES |
| InternalOverheadBenchmark | qty=300, sessions=8 | VT | PLATFORM | 3,36 | 0,05 | -98,4% | 6,95e-11 | 1,75e-03 | 52,952 | 1,000 | 0,0056 | YES |
| InternalOverheadBenchmark | qty=1, sessions=8 | VT | PLATFORM | 13,10 | 0,17 | -98,7% | 1,55e-11 | 1,75e-03 | 63,203 | 1,000 | 0,0056 | YES |
| InternalOverheadBenchmark | qty=64, sessions=32 | VT | PLATFORM | 10,95 | 0,13 | -98,8% | 1,45e-10 | 1,75e-03 | 46,557 | 1,000 | 0,0056 | YES |
| InternalOverheadBenchmark | qty=64, sessions=1 | VT | PLATFORM | 12,22 | 0,22 | -98,2% | 1,94e-12 | 1,75e-03 | 94,083 | 1,000 | 0,0056 | YES |
| InternalOverheadBenchmark | qty=1, sessions=32 | VT | PLATFORM | 12,28 | 0,12 | -99,0% | 1,92e-10 | 1,75e-03 | 43,769 | 1,000 | 0,0056 | YES |

## Appendix C: Environment Notes

- **JDK**: 25
- **JMH**: 1.37
- **Analysis alpha**: 0.05
- **Bootstrap iterations**: 10000

---

*Report generated by `es.omarall.bench.report.BenchmarkReportGenerator`*
