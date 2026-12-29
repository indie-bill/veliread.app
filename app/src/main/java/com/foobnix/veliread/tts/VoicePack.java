package com.foobnix.veliread.tts;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Metadata descriptor for an on-demand downloadable open-source neural TTS voice pack
 * (Piper / VITS / MeloTTS models run via Sherpa-ONNX on device with zero cloud backend).
 */
public final class VoicePack {
    public final String id;
    public final String displayName;
    public final String languageTag;
    public final String engine;
    public final String license;
    public final long approxSizeBytes;
    public final int sampleRateHz;
    public final String downloadUrl;
    public final List<String> backupUrls;
    public final String sha256;

    public VoicePack(
            String id,
            String displayName,
            String languageTag,
            String engine,
            String license,
            long approxSizeBytes,
            int sampleRateHz,
            String downloadUrl,
            String sha256) {
        this(id, displayName, languageTag, engine, license, approxSizeBytes, sampleRateHz,
                downloadUrl, Collections.emptyList(), sha256);
    }

    public VoicePack(
            String id,
            String displayName,
            String languageTag,
            String engine,
            String license,
            long approxSizeBytes,
            int sampleRateHz,
            String downloadUrl,
            List<String> backupUrls,
            String sha256) {
        this.id = id;
        this.displayName = displayName;
        this.languageTag = languageTag;
        this.engine = engine;
        this.license = license;
        this.approxSizeBytes = approxSizeBytes;
        this.sampleRateHz = sampleRateHz;
        this.downloadUrl = downloadUrl;
        this.backupUrls = backupUrls == null ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(backupUrls));
        this.sha256 = sha256;
    }

    /** Ordered list of candidate download URLs (primary official release followed by backup mirrors). */
    public List<String> allCandidateUrls() {
        List<String> list = new ArrayList<>();
        if (downloadUrl != null && !downloadUrl.isEmpty()) list.add(downloadUrl);
        list.addAll(backupUrls);
        return list;
    }

    public double approxSizeMb() {
        return approxSizeBytes / (1024.0 * 1024.0);
    }

    public String localArchiveName() {
        return id + ".tar.bz2";
    }
}
