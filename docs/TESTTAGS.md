# Test tags

Naming: `screen_element`, plus `_N` for repeated items (N = number). Every tag is set with `Modifier.testTag`.
Icons and buttons without visible text also have a `contentDescription` (it is what TalkBack reads).

## Quran list (`QuranListScreen.kt`)
| Tag | What |
| --- | --- |
| `quran_tab_surahs` | Chip: show the surah list |
| `quran_tab_juz` | Chip: show the juz list |
| `quran_chooseTranslation` | Button with the chosen translation's title |
| `quran_search` | Button "Search": opens the search screen |
| `quran_continueReading` | Button "Continue from S:A" (only when a last position exists) |
| `surah-N` | Surah row, N = 1..114. Old name, kept because an existing test uses it |
| `quran_juz_N` | Juz row, N = 1..30. Opens the surah at the juz start ayah |

## Reader (`ReaderScreen.kt`)
| Tag | What |
| --- | --- |
| `reader_back` | Back button |
| `reader_textSize` | Opens the text size dialog |
| `reader_ayah_N` | Ayah card, N = ayah number. Tap selects, long-press opens the menu |
| `reader_menu_N` | The ⋮ button, only on the selected ayah. contentDescription "More options" |
| `reader_action_bookmark`, `reader_action_share`, `reader_action_copy`, `reader_action_tafsir` | Menu items. Tafsir exists only when the language has a tafsir in the source list |
| `reader_fontDialog` | The text size dialog |
| `reader_arabicSlider`, `reader_translationSlider` | Sliders (Arabic 20-44 sp, translation 14-24 sp) |
| `reader_fontDone` | Closes the dialog and saves the sizes |

| `reader_action_note` | Menu item "Add note" or "Edit note" |
| `reader_note_N` | The note text under ayah N (only when a note exists) |

TalkBack: each ayah card also offers the same actions as custom accessibility actions (no action needs a gesture).

## Note dialog (`NoteDialog.kt`)
| Tag | What |
| --- | --- |
| `note_dialog` | The dialog |
| `note_input` | Text field (at most 2,000 characters; a counter shows the length) |
| `note_save` | Save. A blank text deletes the note |
| `note_delete` | Delete note (only when a note exists) |
| `note_cancel` | Cancel |

## Tafsir dialog (`QuranTab.kt`)
| Tag | What |
| --- | --- |
| `tafsir_dialog` | The dialog |
| `tafsir_text` | The tafsir text of one ayah, as received |
| `tafsir_close` | Close button |

## Home daily ayah (`DailyAyahCard.kt`)
| Tag | What |
| --- | --- |
| `home_dailyAyah` | The card. Shown on Home below the prayer list |
| `home_dailyAyahChoose` | One line shown when no translation is chosen yet |
| `home_dailyAyahArabic`, `home_dailyAyahTranslation` | The ayah text, as received |
| `home_dailyAyahShare` | Share button (shares the whole ayah with reference and source line) |
| `home_dailyAyahRetry` | Retry, only after a failed load |

The reference label "S:A" has contentDescription "Daily ayah, S:A".

## Search (`SearchScreen.kt`)
| Tag | What |
| --- | --- |
| `search_back` | Back button (to the Quran list) |
| `search_input` | Search box (disabled until a translation is chosen) |
| `search_status` | One line under the box (preparing, type more, searching, results count, no results, errors). Announced politely by TalkBack |
| `search_partial` | Extra line "Searching the N of 114 surahs saved on this phone" (only when 1 to 113 surahs are saved) |
| `search_retry` | Retry button, only after the index or the search failed |
| `search_result_S_A` | A result card for ayah S:A. Tap opens the reader at that ayah. Shows Arabic, translation and the source line |

## Not yet tagged
Home, Prayer times, Settings, Location, Welcome and More screens were written before this scheme. Older tests find them by text.

## Quran list: offline download (`DownloadSection.kt`)
| Tag | What |
| --- | --- |
| `quran_download_offer` | Button "Download for offline (Wi-Fi)". Starts the background download |
| `quran_download_status` | Text: "N of 114 surahs saved", waiting, running or stopped line |
| `quran_download_progress` | Progress bar, N / 114 |
| `quran_download_cancel` | Button "Cancel download" (while waiting or running) |
| `quran_download_retry` | Button "Retry" (after the download stopped) |
| `quran_download_saved` | Text "Saved for offline use" (all 114 surahs are on the phone) |
| `quran_download_mobile` | Whole row is one switch (48 dp tall): "Also download on mobile data". Shown until all 114 surahs are saved. Off = Wi-Fi only (default). Turning it on or off while a download waits or runs restarts the job with the new rule |
| `quran_download_size` | Text "Saved text uses X on this phone." (only when at least 1 surah is saved) |
| `quran_download_delete` | Button "Delete saved surahs" (when something is saved and no download is waiting or running). Opens the confirm dialog |
| `quran_download_delete_confirm` | Dialog button "Delete" |
| `quran_download_delete_keep` | Dialog button "Keep" |

