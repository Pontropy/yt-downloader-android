package com.pontropy.ytplayer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NewFeaturesTest {

    @Test
    fun parseSearchResultsFiltersChannelTabsAndBuildsThumbnails() {
        val sampleJson = """
            {
              "id": "daft punk",
              "_type": "playlist",
              "entries": [
                {
                  "ie_key": "YoutubeTab",
                  "id": "UC_artist",
                  "url": "https://music.youtube.com/browse/UC_artist"
                },
                {
                  "ie_key": "Youtube",
                  "id": "5NV6Rdv1a3I",
                  "title": "Daft Punk - Get Lucky",
                  "uploader": "Daft Punk",
                  "duration": 249,
                  "view_count": 1250000
                },
                {
                  "ie_key": "Youtube",
                  "id": "dead1234567",
                  "title": "[Deleted video]"
                }
              ]
            }
        """.trimIndent()

        val results = MetadataJsonParser.parseSearchResults(sampleJson, isMusicSource = true)
        assertEquals(1, results.size)
        val first = results.first()
        assertEquals("5NV6Rdv1a3I", first.id)
        assertEquals("Daft Punk - Get Lucky", first.title)
        assertEquals("Daft Punk", first.artist)
        assertEquals(249, first.durationSeconds)
        assertTrue(first.isMusic)
        assertEquals("https://i.ytimg.com/vi/5NV6Rdv1a3I/hqdefault.jpg", first.thumbnailUrl)
        assertEquals("1.3M просмотров", first.viewCountText)
    }

    @Test
    fun versionComparatorHandlesDemoAndStableReleases() {
        assertFalse(VersionComparator.isRemoteNewer("0.2.0-beta-demo", "v0.1.0-beta"))
        assertFalse(VersionComparator.isRemoteNewer("0.2.0-beta-demo", "v0.2.0-beta"))
        assertTrue(VersionComparator.isRemoteNewer("0.2.0-beta-demo", "v0.2.0"))
        assertTrue(VersionComparator.isRemoteNewer("0.1.0-beta", "v0.2.0-beta"))
        assertTrue(VersionComparator.isRemoteNewer("0.2.0", "v0.2.1"))
    }

    @Test
    fun parseGitHubReleaseJsonExtractsApkAsset() {
        val raw = """
            {
              "tag_name": "v0.3.0",
              "name": "YT Downloader 0.3.0",
              "body": "Added search tab",
              "html_url": "https://github.com/Pontropy/yt-downloader-android/releases/tag/v0.3.0",
              "assets": [
                {
                  "name": "YT-Downloader.apk",
                  "size": 12345678,
                  "browser_download_url": "https://example.com/YT-Downloader.apk"
                }
              ]
            }
        """.trimIndent()

        val parsed = VersionComparator.parseGitHubReleaseJson(raw, currentVersion = "0.2.0-beta-demo")
        assertNotNull(parsed)
        assertEquals("v0.3.0", parsed?.tagName)
        assertEquals("YT-Downloader.apk", parsed?.apkName)
        assertEquals(12345678L, parsed?.apkSizeBytes)
        assertTrue(parsed?.isNewerThanCurrent == true)
    }

    @Test
    fun extractTagAndApkFromWebFallback() {
        val tag = VersionComparator.extractTagFromReleaseUrl(
            "https://github.com/Pontropy/yt-downloader-android/releases/tag/v0.1.0-beta"
        )
        assertEquals("v0.1.0-beta", tag)

        val html = """<li><a href="/Pontropy/yt-downloader-android/releases/download/v0.1.0-beta/YT-Downloader.apk">YT-Downloader.apk</a></li>"""
        assertEquals(
            "https://github.com/Pontropy/yt-downloader-android/releases/download/v0.1.0-beta/YT-Downloader.apk",
            VersionComparator.extractApkUrlFromAssetsHtml(html, "v0.1.0-beta"),
        )

        val migrated = VersionComparator.extractAndroidVersion(
            "v1.0.0",
            "Release YT Downloader — Desktop v1.0.0 & Android v0.4.0 · Pontropy/yt-downloader",
            "",
        )
        assertEquals("v0.4.0", migrated)
        assertTrue(VersionComparator.isRemoteNewer("0.3.1", migrated))
    }

    @Test
    fun subtitleParserParsesSrtVttAndTracksActiveCue() {
        val srt = """
            1
            00:00:01,000 --> 00:00:03,500
            <i>Первая</i> строка

            2
            00:00:04,000 --> 00:00:07,200
            Вторая строка
        """.trimIndent()

        val cues = SubtitleParser.parse(srt)
        assertEquals(2, cues.size)
        assertEquals("Первая строка", cues[0].text)
        assertEquals(1000L, cues[0].startMs)
        assertEquals(3500L, cues[0].endMs)

        assertEquals(0, SubtitleParser.findActiveCueIndex(cues, 2000L))
        assertEquals(1, SubtitleParser.findActiveCueIndex(cues, 5000L))

        val vtt = """
            WEBVTT

            00:05.500 --> 00:08.000
            Rolling text

            00:08.100 --> 00:10.000
            Rolling text
        """.trimIndent()

        val vttCues = SubtitleParser.parse(vtt)
        assertEquals(1, vttCues.size)
        assertEquals(5500L, vttCues[0].startMs)
        assertEquals(10000L, vttCues[0].endMs)
    }

    @Test
    fun relativeDateFormatterRoundsWeeksMonthsAndYears() {
        assertEquals("5 дн. назад", RelativeDateFormatter.formatFromRaw("5 days ago"))
        assertEquals("2 нед. назад", RelativeDateFormatter.formatFromRaw("11d ago"))
        assertEquals("3 нед. назад", RelativeDateFormatter.formatFromRaw("3w ago"))
        assertEquals("1 мес. назад", RelativeDateFormatter.formatFromRaw("1mo ago"))
        assertEquals("1 год назад", RelativeDateFormatter.formatFromRaw("1 year ago"))
        assertEquals("2 года назад", RelativeDateFormatter.formatFromRaw("2 years ago"))
        assertEquals("5 лет назад", RelativeDateFormatter.formatFromRaw("5 years ago"))
        assertEquals("В эфире", RelativeDateFormatter.formatFromRaw(isLive = true))

        val baseNow = 1_764_500_000_000L
        val tenDaysAgo = (baseNow - 10L * 86_400_000L) / 1000L
        assertEquals("1 нед. назад", RelativeDateFormatter.formatFromRaw(timestampSeconds = tenDaysAgo, nowMillis = baseNow))
    }

    @Test
    fun parseYoutubeWebSearchHtmlExtractsDateViewsAndDuration() {
        val html = """
            <html><script>var ytInitialData = {"contents":{"twoColumnSearchResultsRenderer":{"primaryContents":{"sectionListRenderer":{"contents":[{"itemSectionRenderer":{"contents":[{"videoRenderer":{"videoId":"nx32Ue0AAA0","title":{"runs":[{"text":"a rainy night lofi"}]},"ownerText":{"runs":[{"text":"Lofi Girl"}]},"publishedTimeText":{"simpleText":"11d ago"},"shortViewCountText":{"simpleText":"575K views"},"lengthText":{"simpleText":"8:00:00"},"thumbnail":{"thumbnails":[{"url":"https://i.ytimg.com/vi/nx32Ue0AAA0/hqdefault.jpg"}]}}}]}}]}}}}};</script></html>
        """.trimIndent()
        val items = MetadataJsonParser.parseYoutubeWebSearchHtml(html)
        assertEquals(1, items.size)
        val item = items.first()
        assertEquals("nx32Ue0AAA0", item.id)
        assertEquals("a rainy night lofi", item.title)
        assertEquals("Lofi Girl", item.artist)
        assertEquals("2 нед. назад", item.publishedAgo)
        assertEquals("575K просмотров", item.viewCountText)
        assertEquals(28800, item.durationSeconds)
    }

    @Test
    fun parseYoutubeSearchSupportsLockupViewModelAndSkipsChannels() {
        val rawJson = """
            {
              "contents": {
                "twoColumnSearchResultsRenderer": {
                  "primaryContents": {
                    "sectionListRenderer": {
                      "contents": [
                        {
                          "itemSectionRenderer": {
                            "contents": [
                              {
                                "lockupViewModel": {
                                  "contentId": "UCte_f4q6KbaibiXzJ7JwV-g",
                                  "contentType": "LOCKUP_CONTENT_TYPE_CHANNEL",
                                  "metadata": {
                                    "lockupMetadataViewModel": {
                                      "title": { "content": "FISPECKT" }
                                    }
                                  }
                                }
                              },
                              {
                                "lockupViewModel": {
                                  "contentId": "Ui1sL5GivpQ",
                                  "contentType": "LOCKUP_CONTENT_TYPE_VIDEO",
                                  "contentImage": {
                                    "thumbnailViewModel": {
                                      "image": {
                                        "sources": [{ "url": "https://i.ytimg.com/vi/Ui1sL5GivpQ/hq720.jpg" }]
                                      },
                                      "overlays": [
                                        {
                                          "thumbnailBottomOverlayViewModel": {
                                            "badges": [
                                              {
                                                "thumbnailBadgeViewModel": {
                                                  "text": "21:11",
                                                  "badgeStyle": "THUMBNAIL_OVERLAY_BADGE_STYLE_DEFAULT"
                                                }
                                              }
                                            ]
                                          }
                                        }
                                      ]
                                    }
                                  },
                                  "metadata": {
                                    "lockupMetadataViewModel": {
                                      "title": { "content": "Unusual Gaming Gear" },
                                      "metadata": {
                                        "contentMetadataViewModel": {
                                          "metadataRows": [
                                            {
                                              "lockupContentMetadataRowExtension": { "contentType": "METADATA_ROW_CONTENT_TYPE_BYLINE" },
                                              "metadataParts": [
                                                { "avatarStack": { "avatarStackViewModel": { "text": { "content": "FISPECKT" } } } },
                                                { "text": { "content": "353K" }, "accessibilityLabel": "353 thousand views" },
                                                { "text": { "content": "10d ago" }, "accessibilityLabel": "10 days ago" }
                                              ]
                                            },
                                            { "isSpacerRow": true },
                                            {
                                              "lockupContentMetadataRowExtension": { "contentType": "METADATA_ROW_CONTENT_TYPE_DESCRIPTION" },
                                              "metadataParts": [
                                                { "text": { "content": "Available for 2 days only" } }
                                              ]
                                            }
                                          ]
                                        }
                                      }
                                    }
                                  }
                                }
                              },
                              {
                                "lockupViewModel": {
                                  "contentId": "jfKfPfyJRdk",
                                  "contentType": "LOCKUP_CONTENT_TYPE_VIDEO",
                                  "contentImage": {
                                    "thumbnailViewModel": {
                                      "overlays": [
                                        {
                                          "thumbnailBottomOverlayViewModel": {
                                            "badges": [
                                              {
                                                "thumbnailBadgeViewModel": {
                                                  "text": "LIVE",
                                                  "badgeStyle": "THUMBNAIL_OVERLAY_BADGE_STYLE_LIVE"
                                                }
                                              }
                                            ]
                                          }
                                        }
                                      ]
                                    }
                                  },
                                  "metadata": {
                                    "lockupMetadataViewModel": {
                                      "title": { "content": "lofi hip hop radio" },
                                      "metadata": {
                                        "contentMetadataViewModel": {
                                          "metadataRows": [
                                            {
                                              "metadataParts": [
                                                { "text": { "content": "Lofi Girl" } },
                                                { "text": { "content": "12K watching" } }
                                              ]
                                            }
                                          ]
                                        }
                                      }
                                    }
                                  }
                                }
                              }
                            ]
                          }
                        }
                      ]
                    }
                  }
                }
              }
            }
        """.trimIndent()

        val items = MetadataJsonParser.parseYoutubeSearchJson(rawJson)
        assertEquals(2, items.size)

        val vod = items[0]
        assertEquals("Ui1sL5GivpQ", vod.id)
        assertEquals("FISPECKT", vod.artist)
        assertEquals("353K просмотров", vod.viewCountText)
        assertEquals("1 нед. назад", vod.publishedAgo)
        assertEquals(1271, vod.durationSeconds)
        assertFalse(RelativeDateFormatter.looksLikeRelativeDate("Santiago"))

        val live = items[1]
        assertEquals("jfKfPfyJRdk", live.id)
        assertEquals("Lofi Girl", live.artist)
        assertEquals("12K смотрят", live.viewCountText)
        assertEquals("В эфире", live.publishedAgo)
    }

    @Test
    fun parseYoutubeSearchPayloadExtractsChannelRendererAndLockupChannels() {
        val rawJson = """
            {
              "contents": {
                "twoColumnSearchResultsRenderer": {
                  "primaryContents": {
                    "sectionListRenderer": {
                      "contents": [
                        {
                          "itemSectionRenderer": {
                            "contents": [
                              {
                                "channelRenderer": {
                                  "channelId": "UCte_f4q6KbaibiXzJ7JwV-g",
                                  "title": { "simpleText": "FISPECKT" },
                                  "subscriberCountText": { "simpleText": "@FISPECKT" },
                                  "videoCountText": { "simpleText": "996K subscribers" },
                                  "thumbnail": { "thumbnails": [{ "url": "//yt3.ggpht.com/avatar1=s176" }] },
                                  "ownerBadges": [{ "metadataBadgeRenderer": { "style": "BADGE_STYLE_TYPE_VERIFIED" } }],
                                  "descriptionSnippet": { "runs": [{ "text": "Gaming gear" }] }
                                }
                              },
                              {
                                "lockupViewModel": {
                                  "contentId": "UCMHpfbgM3uU1LX5Py6WUJig",
                                  "contentType": "LOCKUP_CONTENT_TYPE_CHANNEL",
                                  "contentImage": {
                                    "decoratedAvatarViewModel": {
                                      "avatar": {
                                        "avatarViewModel": {
                                          "image": { "sources": [{ "url": "//yt3.ggpht.com/avatar2=s176" }] }
                                        }
                                      }
                                    }
                                  },
                                  "metadata": {
                                    "lockupMetadataViewModel": {
                                      "title": { "content": "FISPECKTYS" },
                                      "metadata": {
                                        "contentMetadataViewModel": {
                                          "metadataRows": [
                                            {
                                              "metadataParts": [
                                                { "text": { "content": "@FISPECKTYS" } },
                                                { "text": { "content": "73.4K subscribers" } }
                                              ]
                                            }
                                          ]
                                        }
                                      }
                                    }
                                  }
                                }
                              }
                            ]
                          }
                        }
                      ]
                    }
                  }
                }
              }
            }
        """.trimIndent()

        val page = MetadataJsonParser.parseYoutubeSearchPayloadJson(rawJson)
        assertEquals(2, page.channels.size)

        val first = page.channels[0]
        assertEquals("UCte_f4q6KbaibiXzJ7JwV-g", first.channelId)
        assertEquals("FISPECKT", first.title)
        assertEquals("@FISPECKT", first.handle)
        assertEquals("996K подписчиков", first.subscriberCountText)
        assertEquals("https://yt3.ggpht.com/avatar1=s176", first.avatarUrl)
        assertTrue(first.isVerified)
        assertEquals("Gaming gear", first.description)

        val second = page.channels[1]
        assertEquals("UCMHpfbgM3uU1LX5Py6WUJig", second.channelId)
        assertEquals("@FISPECKTYS", second.handle)
        assertEquals("73.4K подписчиков", second.subscriberCountText)
        assertEquals("https://yt3.ggpht.com/avatar2=s176", second.avatarUrl)
    }

    @Test
    fun parseChannelBrowseJsonExtractsHeaderBannerLatestAndPopularToken() {
        val rawBrowse = """
            {
              "header": {
                "pageHeaderRenderer": {
                  "content": {
                    "pageHeaderViewModel": {
                      "title": {
                        "dynamicTextViewModel": {
                          "text": {
                            "content": "FISPECKT",
                            "attachmentRuns": [{ "element": { "type": { "imageType": { "image": { "sources": [{ "clientResource": { "imageName": "CHECK_CIRCLE_FILLED" } }] } } } } }]
                          }
                        }
                      },
                      "banner": {
                        "imageBannerViewModel": {
                          "image": {
                            "sources": [
                              { "url": "https://yt3.googleusercontent.com/banner_small" },
                              { "url": "https://yt3.googleusercontent.com/banner_med" },
                              { "url": "https://yt3.googleusercontent.com/banner_hd" }
                            ]
                          }
                        }
                      },
                      "image": {
                        "decoratedAvatarViewModel": {
                          "avatar": {
                            "avatarViewModel": {
                              "image": { "sources": [{ "url": "https://yt3.googleusercontent.com/avatar_hd" }] }
                            }
                          }
                        }
                      },
                      "metadata": {
                        "contentMetadataViewModel": {
                          "metadataRows": [
                            { "metadataParts": [{ "text": { "content": "@FISPECKT" } }] },
                            { "metadataParts": [{ "text": { "content": "996K subscribers" } }, { "text": { "content": "185 videos" } }] }
                          ]
                        }
                      }
                    }
                  }
                }
              },
              "contents": {
                "twoColumnBrowseResultsRenderer": {
                  "tabs": [
                    {
                      "tabRenderer": {
                        "title": "Videos",
                        "selected": true,
                        "endpoint": { "browseEndpoint": { "params": "EgZ2aWRlb3PyBgQKAjoA" } },
                        "content": {
                          "richGridRenderer": {
                            "header": {
                              "chipBarViewModel": {
                                "chips": [
                                  { "chipViewModel": { "text": "Latest", "selected": true } },
                                  {
                                    "chipViewModel": {
                                      "text": "Popular",
                                      "selected": false,
                                      "tapCommand": {
                                        "innertubeCommand": {
                                          "continuationCommand": { "token": "POPULAR_TOKEN_123" }
                                        }
                                      }
                                    }
                                  }
                                ]
                              }
                            },
                            "contents": [
                              {
                                "richItemRenderer": {
                                  "content": {
                                    "lockupViewModel": {
                                      "contentId": "PSnYU7nPn8A",
                                      "contentType": "LOCKUP_CONTENT_TYPE_VIDEO",
                                      "contentImage": {
                                        "thumbnailViewModel": {
                                          "overlays": [
                                            {
                                              "thumbnailBottomOverlayViewModel": {
                                                "badges": [
                                                  { "thumbnailBadgeViewModel": { "text": "19:01", "badgeStyle": "THUMBNAIL_OVERLAY_BADGE_STYLE_DEFAULT" } }
                                                ]
                                              }
                                            }
                                          ]
                                        }
                                      },
                                      "metadata": {
                                        "lockupMetadataViewModel": {
                                          "title": { "content": "RANDOM Gaming Gear" },
                                          "metadata": {
                                            "contentMetadataViewModel": {
                                              "metadataRows": [
                                                {
                                                  "metadataParts": [
                                                    { "text": { "content": "37K views" } },
                                                    { "text": { "content": "4 hours ago" } }
                                                  ]
                                                }
                                              ]
                                            }
                                          }
                                        }
                                      }
                                    }
                                  }
                                }
                              }
                            ]
                          }
                        }
                      }
                    }
                  ]
                }
              }
            }
        """.trimIndent()

        val preview = ChannelSearchEntry(channelId = "UCte_f4q6KbaibiXzJ7JwV-g", title = "FISPECKT")
        val profile = MetadataJsonParser.parseChannelBrowseJson(rawBrowse, preview)
        assertNotNull(profile)
        assertEquals("FISPECKT", profile?.title)
        assertEquals("@FISPECKT", profile?.handle)
        assertEquals("996K подписчиков", profile?.subscriberCountText)
        assertEquals("185 видео", profile?.videoCountText)
        assertEquals("https://yt3.googleusercontent.com/banner_hd", profile?.bannerUrl)
        assertEquals("https://yt3.googleusercontent.com/avatar_hd", profile?.avatarUrl)
        assertTrue(profile?.isVerified == true)
        assertEquals("POPULAR_TOKEN_123", profile?.popularToken)
        assertEquals(1, profile?.latestVideos?.size)

        val video = profile?.latestVideos?.first()
        assertEquals("PSnYU7nPn8A", video?.id)
        assertEquals("FISPECKT", video?.artist)
        assertEquals("37K просмотров", video?.viewCountText)
        assertEquals("4 ч. назад", video?.publishedAgo)
        assertEquals(1141, video?.durationSeconds)
    }

    @Test
    fun defaultThemeIsNothingOsAndReleaseVersionProgressionWorks() {
        assertEquals(AppThemeMode.NOTHING_OS, AppSettings().themeMode)
        assertEquals(AppThemeMode.NOTHING_OS, AppThemeMode.fromId(null))
        assertTrue(VersionComparator.isRemoteNewer("0.1.0-beta", "v0.2.0"))
        assertTrue(VersionComparator.isRemoteNewer("0.1.1-beta", "v0.2.0"))
        assertFalse(VersionComparator.isRemoteNewer("0.2.0", "v0.2.0"))
        assertTrue(VersionComparator.isRemoteNewer("0.2.0", "v0.3.0"))
        assertFalse(VersionComparator.isRemoteNewer("0.3.0", "v0.3.0"))
    }

    @Test
    fun presetFlagBuilderAddsSponsorBlockFlagOnlyWhenRequested() {
        val withoutSb = PresetFlagBuilder.buildArgs(
            quality = QualityPreset.VIDEO_1080P,
            audioCode = "ru",
            sponsorBlockRemoveSponsor = false,
        )
        assertFalse(withoutSb.any { it.first == "--sponsorblock-remove" })

        val withSb = PresetFlagBuilder.buildArgs(
            quality = QualityPreset.VIDEO_1080P,
            audioCode = "ru",
            sponsorBlockRemoveSponsor = true,
        )
        assertTrue(withSb.contains("--sponsorblock-remove" to "sponsor"))
    }

    @Test
    fun subscriptionDiffFindsOnlyUnseenLeadingVideos() {
        val feed = listOf("v5", "v4", "v3", "v2", "v1").map { id ->
            SearchResultEntry(
                id = id,
                url = "https://www.youtube.com/watch?v=$id",
                title = "Video $id",
                artist = "Creator",
                durationSeconds = 120,
            )
        }

        assertTrue(SubscriptionDiff.findNewVideosSince(feed, lastSeenVideoId = null).isEmpty())
        assertTrue(SubscriptionDiff.findNewVideosSince(feed, lastSeenVideoId = "v5").isEmpty())

        val unseen = SubscriptionDiff.findNewVideosSince(feed, lastSeenVideoId = "v2", maxItems = 2)
        assertEquals(listOf("v5", "v4"), unseen.map { it.id })

        val unseenBeforeV3 = SubscriptionDiff.findNewVideosSince(feed, lastSeenVideoId = "v3", maxItems = 5)
        assertEquals(listOf("v5", "v4"), unseenBeforeV3.map { it.id })
    }

    @Test
    fun parseDirectStreamUrlPrefersTopLevelUrlAndFallsBackToFormats() {
        val topLevelJson = """
            {
              "url": "https://rr1---sn.googlevideo.com/videoplayback?id=top",
              "formats": [
                { "url": "https://fallback", "acodec": "mp4a.40.2", "vcodec": "avc1" }
              ]
            }
        """.trimIndent()
        assertEquals(
            "https://rr1---sn.googlevideo.com/videoplayback?id=top",
            MetadataJsonParser.parseDirectStreamUrl(topLevelJson, isAudioOnly = false),
        )

        val formatsJson = """
            {
              "formats": [
                { "url": "https://audio-only", "acodec": "mp4a.40.2", "vcodec": "none" },
                { "url": "https://video-only", "acodec": "none", "vcodec": "avc1.64001f" },
                { "url": "https://muxed-720p", "acodec": "mp4a.40.2", "vcodec": "avc1.64001f" }
              ]
            }
        """.trimIndent()
        assertEquals(
            "https://muxed-720p",
            MetadataJsonParser.parseDirectStreamUrl(formatsJson, isAudioOnly = false),
        )
        assertEquals(
            "https://muxed-720p",
            MetadataJsonParser.parseDirectStreamUrl(formatsJson, isAudioOnly = true),
        )

        val audioOnlyFormatsJson = """
            {
              "formats": [
                { "url": "https://audio-only-opus", "acodec": "opus", "vcodec": "none" },
                { "url": "https://video-no-audio", "acodec": "none", "vcodec": "vp9" }
              ]
            }
        """.trimIndent()
        assertEquals(
            null,
            MetadataJsonParser.parseDirectStreamUrl(audioOnlyFormatsJson, isAudioOnly = false),
        )
        assertEquals(
            "https://audio-only-opus",
            MetadataJsonParser.parseDirectStreamUrl(audioOnlyFormatsJson, isAudioOnly = true),
        )
    }

    @Test
    fun mediaEntryRemoteStreamExtensionReflectsStreamType() {
        val remoteVideo = MediaEntry(
            id = "stream-1",
            title = "Live Stream Test",
            sourceUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            filePath = "",
            fileName = "",
            qualityLabel = "Онлайн",
            audioLabel = "Поток",
            isAudioOnly = false,
            fileSizeBytes = 0L,
            createdAtMillis = 0L,
            streamUrl = "https://example.com/video.mp4",
            isRemoteStream = true,
        )
        assertEquals("ONLINE", remoteVideo.extension)

        val remoteAudio = remoteVideo.copy(isAudioOnly = true)
        assertEquals("STREAM", remoteAudio.extension)
    }

    @Test
    fun parseDirectStreamBundleExtractsDashSplitStreamsAndFpsMetadata() {
        val dashJson = """
            {
              "http_headers": { "User-Agent": "RootUA/1.0" },
              "requested_formats": [
                {
                  "url": "https://rr2---sn.googlevideo.com/videoplayback?mime=video/mp4",
                  "vcodec": "avc1.64002a",
                  "acodec": "none",
                  "height": 1080,
                  "fps": 60,
                  "http_headers": { "User-Agent": "ExoDashUA/2.0" }
                },
                {
                  "url": "https://rr2---sn.googlevideo.com/videoplayback?mime=audio/mp4",
                  "vcodec": "none",
                  "acodec": "mp4a.40.2",
                  "http_headers": { "User-Agent": "ExoDashUA/2.0" }
                }
              ]
            }
        """.trimIndent()

        val bundle = MetadataJsonParser.parseDirectStreamBundle(dashJson, isAudioOnly = false)
        assertNotNull(bundle)
        assertEquals("https://rr2---sn.googlevideo.com/videoplayback?mime=video/mp4", bundle?.streamUrl)
        assertEquals("https://rr2---sn.googlevideo.com/videoplayback?mime=audio/mp4", bundle?.audioStreamUrl)
        assertEquals("ExoDashUA/2.0", bundle?.userAgent)
        assertEquals(1080, bundle?.height)
        assertEquals(60f, bundle?.fps)
    }
}
