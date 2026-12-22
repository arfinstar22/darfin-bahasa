# DarfinLingo audio

The application selects public teaching audio first. Licensed Wikimedia recordings have individual links and licenses in the lesson catalog. Generated clips use the appropriate Piper language model and display its name and license. Generated audio is synthetic, so pronunciation and regional variation still require independent review. If a clip is absent, an exact matching system voice may be used. Wakatobi's northern and southern source tags must not be silently exchanged.

The public player supports normal and 0.75x speed. Listening only uses items with a usable audio source. If none are available, the class offers vocabulary or translation exercises. The learner is not asked to supply a recording. Existing recordings stored by previous app versions remain untouched. The current web and native Android clients no longer access those recordings or request microphone permission.

`scripts/prepare-neural.py` generates individually indexed MP3s from public lesson text. It checks the source model's licensing information, skips restricted or unclear licenses and records attribution. The resulting clips are hosted in `public/audio/neural` on Pages. Model weights and private inputs are not included. The voice model's output should not be presented as a human speaker's recording. The pipeline runs in the wowo-audio branch and its results are reviewed before promoting to the production branch.

Legacy CMU Flite phonetic packs remain in repository history and are intentionally excluded from educational playback. There is currently no verified native-speaker audio catalog for Wakatobi's four island dialects.
