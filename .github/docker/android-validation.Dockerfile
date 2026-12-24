FROM ubuntu:24.04@sha256:541f4bc68ba6724c7bbf055e3f8e9fd1be134f690a5521a22e7904249ed82f09
# Headless emulator/JDK libraries, based on Google's emulator container recipe.
# The SDK and JDK remain separately versioned read-only mounts in the workflow.
RUN apt-get update && apt-get install -y --no-install-recommends \
    bash ca-certificates coreutils curl findutils grep sed unzip \
    libc6 libstdc++6 libdbus-1-3 libfontconfig1 libfreetype6 libgcc-s1 \
    libpulse0 libasound2t64 libtinfo6 libx11-6 libx11-xcb1 libxcb1 libxdamage1 \
    libnss3 libxcomposite1 libxcursor1 libxi6 libxext6 libxfixes3 \
    libxrandr2 libxrender1 libxtst6 zlib1g libgl1 libegl1 libgbm1 \
    libvulkan1 mesa-vulkan-drivers libxkbcommon0 libglib2.0-0t64 \
    && apt-get clean && rm -rf /var/lib/apt/lists/*
USER 10001:10001
