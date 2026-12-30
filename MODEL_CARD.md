# stt_cy_parakeet_tdt_ctc_110m

Welsh (Cymraeg) acoustic model for Home Assistant Speech-to-Phrase.

This is the far-field round-1 model: the first model (tag `run1`), fine-tuned
further with real room reverberation. On held-out recordings of real Welsh
speakers it matches `run1` on commands (197/200) and moves everyday speech
further from the score gate (lowest 4.67, against 4.56).

Fine-tuned from [`nvidia/parakeet-tdt_ctc-110m`](https://huggingface.co/nvidia/parakeet-tdt_ctc-110m)
(FastConformer hybrid TDT-CTC, 114.7M parameters). Only the CTC branch is
exported. `model.onnx` contains the encoder plus the CTC head (109.3M
parameters) and was exported with
[k2-fsa/sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx)
`scripts/nemo/fast-conformer-hybrid-transducer-ctc/export-onnx-ctc-non-streaming.py`.

## Interface

- Input `audio_signal` float32 `[batch, 80, frames]`: 80-bin log-mel features,
  **not** raw audio. The caller computes the front end.
- Input `length` int64 `[batch]`: the number of mel frames.
- Output `logprobs` float32 `[batch, ceil(frames/8), 1025]`, already log-softmax.
- `tokens.json` / `tokens.txt`: 1025 SentencePiece pieces, `<unk>` at id 0,
  `<blk>` at id 1024.

Front end (matches `nvidia/parakeet-tdt_ctc-110m` and
`speech_to_phrase.features.MelFeaturizer`): 16 kHz mono, 80 mel bins, n_fft 512,
25 ms window (400 samples), 10 ms hop (160 samples), Hann, pre-emphasis 0.97,
power spectrum, natural log, per-feature normalisation.

## Training

**Stage 1 (`run1`):** 294.69 h of speech (Welsh 262.2 h, English
32.5 h), all CC0 except FLEURS (CC-BY-4.0):
- Common Voice Welsh (validated)
- banc-trawsgrifiadau-bangor
- corpws-clllc-wlga
- bu-tts-cy-en (talentau-llais, data-2024)
- lleisiau-arfor
- google/fleurs cy_gb
- enwaucymraeg
- commonvoice_vad_cy
- Common Voice English (GB/IE)

Transcripts are lowercase and unpunctuated over a 56-character Welsh charset
(a–z, 28 accented vowels, apostrophe, space). Numbers are written as words and
hyphens as word breaks, matching how Speech-to-Phrase normalises its grammar.
Audio was deduplicated by content hash against every test set in
`techiaith/asr-benchmark-cy-en-2606`.

**Stage 2 (this checkpoint):** 5,000 more updates on the same data with the
same per-speaker cap.
- Global batch 128, peak learning rate 2e-5, cosine decay to 1e-6.
- Each utterance has a 0.5 chance of being convolved with a measured room
  impulse response.
- The impulse responses come from 1,653 measurements in 37 rooms, balanced to
  30 per room.
- 13 further rooms are held out for the dev set and never used in training.
- The checkpoint was chosen at step 4,600 (CTC validation WER 0.3162).

## Room impulse responses

All four RIR corpora are licensed under CC BY 4.0. Each RIR was modified: one channel taken,
resampled to 16 kHz, trimmed to 1 ms before the peak, truncated at the noise
floor (at most 1.5 s), faded and peak-normalised. Measurements that failed a
decay-quality check were dropped.

- **BUT ReverbDB:** © Igor Szöke, Ladislav Mošner, Kamil Chalupníček, Brno
  University of Technology (BUT Speech@FIT). Szöke et al., "Building and
  Evaluation of a Real Room Impulse Response Dataset", IEEE JSTSP 13(4), 2019,
  doi:10.1109/JSTSP.2019.2917582.
- **ADREAM apartment BRIRs:** Winter, Wierstorf, Podlubne, Forgue, Manhès,
  Herrb, Spors, Raake, Danès (2016), doi:10.5281/zenodo.49357.
- **OK5:** de las Heras, Meyer-Kahlen, Lokki, Arend, "OK5: Spatial Room Impulse
  Responses from 25 Spaces in our Work Environment" (2026),
  doi:10.5281/zenodo.18622201.
- **TU Ilmenau SRIR dataset v1.0:** Klein, Surdu, Aretz, Birth, Edelmann,
  Seitelman, Ziener, Werner, Sporer (2022), doi:10.5281/zenodo.6541444.

## Licence

Apache License 2.0 (see LICENSE). NOTICE carries the attributions required by the
base model's and the training data's licences, and the warnings about use; section
4 of the licence requires anyone who redistributes the model or a derivative to keep
it. The base model, nvidia/parakeet-tdt_ctc-110m (© NVIDIA), is licensed under
CC BY 4.0, whose terms continue to apply to its part of this model. The training
data is not distributed with the model and keeps its own terms: CC0 1.0 for every
speech corpus except FLEURS, which with the four RIR corpora above is CC BY 4.0.

## Intended use and limitations

On-device recognition of spoken Welsh commands with Home Assistant's
Speech-to-Phrase. A research model, not a certified product. Output can be wrong
while appearing confident: tell users that what is recognised is automatic and may
be wrong. Not fit for medical, legal, financial, safety-critical or emergency
settings, or decisions affecting a person, unless a qualified person reviews every
output. It was developed to help organisations provide services in Welsh as good as
those in English, not to replace Welsh-language provision; see NOTICE and
https://huggingface.co/techiaith/stt_cy_parakeet_tdt_ctc_110m for the full text.

Report errors or concerns to techiaith@bangor.ac.uk.
