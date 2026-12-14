package com.lucky_lotto.domain.analytics

/**
 * 2.0 Firebase 이벤트 이름 — 이 파일에서만 정한다(0006 · 0018, docs/requirements/operations.md 2-1절).
 * 보내지 않는 것: 키워드 글자 · 뽑힌 번호 · 지표 값 · QR 안의 번호 · 판매점 이름 · 주소.
 */
object AnalyticsEvent {
    const val SCREEN_VIEW = "screen_view"

    object Screen {
        const val HOME = "home"
        const val LUCKY_DRAW = "lucky_draw"
        const val GOSU_DRAW = "gosu_draw"
        const val WINNER_MAP = "winner_map"
        const val QR_SCAN = "qr_scan"
        const val QR_RESULT = "qr_result"
        const val SETTINGS = "settings"
    }

    // 홈
    const val HOME_ROUND_SWIPE = "home_round_swipe"
    const val HOME_ROUND_LIST_OPEN = "home_round_list_open"
    const val HOME_ROUND_SELECT = "home_round_select"
    const val HOME_MINI_STRIP_CLICK = "home_mini_strip_click"
    const val HOME_LUCKY_CLICK = "home_lucky_click"
    const val HOME_GOSU_CLICK = "home_gosu_click"
    const val HOME_MAP_CLICK = "home_map_click"
    const val HOME_QR_CLICK = "home_qr_click"
    const val HOME_SETTINGS_CLICK = "home_settings_click"
    const val RECORD_EXPAND = "record_expand"
    const val RECORD_COPY = "record_copy"
    const val RECORD_SHARE = "record_share"
    const val RECORD_DELETE_CLICK = "record_delete_click"
    const val RECORD_DELETE_CANCEL = "record_delete_cancel"
    const val RECORD_DELETE = "record_delete"

    // 행운 추첨
    const val LUCKY_DRUM_TAP = "lucky_drum_tap"
    const val LUCKY_RECENT_CHIP_CLICK = "lucky_recent_chip_click"
    const val LUCKY_RECENT_CHIP_DELETE = "lucky_recent_chip_delete"
    const val LUCKY_SUGGEST_CHIP_CLICK = "lucky_suggest_chip_click"
    const val LUCKY_HOW_OPEN = "lucky_how_open"
    const val LUCKY_EMPTY_KEYWORD = "lucky_empty_keyword"
    const val LUCKY_DRAW_START = "lucky_draw_start"

    // 고수 추첨
    const val GOSU_PERIOD_SELECT = "gosu_period_select"
    const val GOSU_PAD_TOGGLE = "gosu_pad_toggle"
    const val GOSU_NUMBER_SELECT = "gosu_number_select"
    const val GOSU_CONDITION_SET = "gosu_condition_set"
    const val GOSU_CONDITION_REMOVE = "gosu_condition_remove"
    const val GOSU_RESET_CLICK = "gosu_reset_click"
    const val GOSU_DRAW_START = "gosu_draw_start"
    const val GOSU_DRAW_IMPOSSIBLE = "gosu_draw_impossible"
    const val GOSU_DRAW_NOT_FOUND = "gosu_draw_not_found"

    // 결과(행운 · 고수 공통)
    const val DRAW_SKIP = "draw_skip"
    const val RESULT_SAVE = "result_save"
    const val RESULT_AGAIN_CLICK = "result_again_click"
    const val RESULT_COPY = "result_copy"
    const val RESULT_SHARE = "result_share"

    // 1등 지도
    const val MAP_ROUND_PREV = "map_round_prev"
    const val MAP_ROUND_NEXT = "map_round_next"
    const val MAP_ROUND_LIST_OPEN = "map_round_list_open"
    const val MAP_ROUND_SELECT = "map_round_select"
    const val MAP_CLUSTER_CLICK = "map_cluster_click"
    const val MAP_STORE_CLICK = "map_store_click"
    const val MAP_WHOLE_CLICK = "map_whole_click"
    const val MAP_DIRECTIONS_CLICK = "map_directions_click"
    const val MAP_LOAD_FAIL = "map_load_fail"
    const val MAP_RETRY_CLICK = "map_retry_click"

    // QR
    const val QR_PERMISSION_RESULT = "qr_permission_result"
    const val QR_PERMISSION_SETTINGS_CLICK = "qr_permission_settings_click"
    const val QR_SCAN_SUCCESS = "qr_scan_success"
    const val QR_SCAN_INVALID = "qr_scan_invalid"
    const val QR_RESULT_VIEW = "qr_result_view"
    const val QR_RESCAN_CLICK = "qr_rescan_click"

    // 설정
    const val SETTINGS_COFFEE_CLICK = "settings_coffee_click"
    const val COFFEE_PURCHASE = "coffee_purchase"
    const val SETTINGS_REVIEW_CLICK = "settings_review_click"
    const val SETTINGS_CONTACT_CLICK = "settings_contact_click"
    const val SETTINGS_LICENSE_CLICK = "settings_license_click"

    // 업데이트
    const val UPDATE_POPUP_VIEW = "update_popup_view"
    const val UPDATE_CLICK = "update_click"
    const val UPDATE_LATER_CLICK = "update_later_click"

    // 광고
    const val AD_SHOW = "ad_show"
    const val AD_FAIL = "ad_fail"

    // 회차 받기(0037)
    const val ROUND_UPDATE_FAIL = "round_update_fail"

    object Param {
        const val SCREEN_NAME = "screen_name"
        const val FROM = "from"
        const val TYPE = "type"
        const val KEYWORD_FROM = "keyword_from"
        const val PERIOD = "period"
        const val OPEN = "open"
        const val MODE = "mode"
        const val CONDITION = "condition"
        const val IS_TOP = "is_top"
        const val CONDITIONS = "conditions"
        const val INCLUDE_COUNT = "include_count"
        const val EXCLUDE_COUNT = "exclude_count"
        const val GRANTED = "granted"
        const val RESULT = "result"
        const val BEST_RANK = "best_rank"
        const val KIND = "kind"
        const val AD_TYPE = "ad_type"
        const val PLACE = "place"
        const val REASON = "reason"
        const val ROUND = "round"
    }

    object Value {
        const val TILE = "tile"
        const val EMPTY = "empty"
        const val TYPED = "typed"
        const val RECENT = "recent"
        const val SUGGEST = "suggest"
        const val INCLUDE = "include"
        const val EXCLUDE = "exclude"
        const val TOP = "top"
        const val PAD = "pad"
        const val PIN = "pin"
        const val LIST = "list"
        const val WIN = "win"
        const val LOSE = "lose"
        const val NOT_DRAWN = "not_drawn"
        const val INVALID = "invalid"
        const val RESULT = "result"
        const val SUCCESS = "success"
        const val CANCEL = "cancel"
        const val ERROR = "error"
        const val PENDING = "pending"
        const val FORCED = "forced"
        const val RECOMMEND = "recommend"
        const val APP_OPEN = "app_open"
        const val INTERSTITIAL = "interstitial"
        const val NONE = "none"
        const val NETWORK = "network"
        const val SERVER = "server"
        const val FORMAT = "format"
        const val BAD_VALUE = "bad_value"
        const val MISSING = "missing"
    }
}
