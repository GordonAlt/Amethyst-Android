//
// Created by maks on 19.06.2023.
//

#define _GNU_SOURCE // we are GNU GPLv3

#include <errno.h>
#include <linux/limits.h>
#include <unistd.h>
#include <stdio.h>
#include <fcntl.h>
#include <stdlib.h>
#include <sched.h>
#include <string.h>

#define FREQ_MAX 256
void bigcore_format_cpu_path(char* buffer, unsigned int cpu_core) {
    snprintf(buffer, PATH_MAX, "/sys/devices/system/cpu/cpu%i/cpufreq/cpuinfo_max_freq", cpu_core);
}

void bigcore_set_affinity() {
    char path_buffer[PATH_MAX];
    char freq_buffer[FREQ_MAX];
    unsigned long core_freq;
    unsigned long max_freq = 0;
    unsigned long core_freqs[CPU_SETSIZE];
    unsigned int corecnt = 0;
    while(corecnt < CPU_SETSIZE) {
        bigcore_format_cpu_path(path_buffer, corecnt);
        int corefreqfd = open(path_buffer, O_RDONLY);
        if(corefreqfd == -1) {
            break;
        }
        ssize_t read_count = read(corefreqfd, freq_buffer, FREQ_MAX - 1);
        close(corefreqfd);
        if(read_count <= 0) {
            break;
        }
        freq_buffer[read_count] = 0;
        core_freq = strtoul(freq_buffer, NULL, 10);
        core_freqs[corecnt] = core_freq;
        if(core_freq > max_freq) {
            max_freq = core_freq;
        }
        corecnt++;
    }
    if(corecnt == 0 || max_freq == 0) {
        printf("bigcore: no CPU frequency info, leaving affinity unchanged\n");
        return;
    }
    cpu_set_t bigcore_affinity_set;
    CPU_ZERO(&bigcore_affinity_set);
    // Limit to the fast cores (within 75% of the top frequency) instead of one core.
    // Threads created later inherit this mask, so pinning every JVM thread to one
    // core would slow down chunk building and GC.
    unsigned long threshold = max_freq - (max_freq / 4);
    int pinned = 0;
    for(unsigned int i = 0; i < corecnt; i++) {
        if(core_freqs[i] >= threshold) {
            CPU_SET_S(i, CPU_SETSIZE, &bigcore_affinity_set);
            pinned++;
        }
    }
    if(pinned == 0) return;
    int result = sched_setaffinity(0, CPU_SETSIZE, &bigcore_affinity_set);
    if(result != 0) {
        printf("bigcore: setting affinity failed: %s\n", strerror(errno));
    }else{
        printf("bigcore: limited current thread to %d fast core(s), max frequency %lu kHz\n", pinned, max_freq);
    }
}
