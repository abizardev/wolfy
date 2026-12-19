package com.abizar.wolfy.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.abizar.wolfy.R

object SolarIcons {
    @DrawableRes val Wallet: Int = R.drawable.ic_solar_wallet
    @DrawableRes val Home: Int = R.drawable.ic_solar_home
    @DrawableRes val Overview: Int = R.drawable.ic_solar_overview
    @DrawableRes val History: Int = R.drawable.ic_solar_history
    @DrawableRes val Bill: Int = R.drawable.ic_solar_bill
    @DrawableRes val BillList: Int = R.drawable.ic_solar_bill_list
    @DrawableRes val Bookmark: Int = R.drawable.ic_solar_bookmark
    @DrawableRes val Suitcase: Int = R.drawable.ic_solar_suitcase
    @DrawableRes val PieChart: Int = R.drawable.ic_solar_pie_chart
    @DrawableRes val BarChart: Int = R.drawable.ic_solar_bar_chart
    @DrawableRes val GraphUp: Int = R.drawable.ic_solar_graph_up
    @DrawableRes val User: Int = R.drawable.ic_solar_user
    @DrawableRes val UsersGroup: Int = R.drawable.ic_solar_users_group

    @DrawableRes val Add: Int = R.drawable.ic_solar_add
    @DrawableRes val AddCircle: Int = R.drawable.ic_solar_add_circle
    @DrawableRes val Close: Int = R.drawable.ic_solar_close
    @DrawableRes val Check: Int = R.drawable.ic_solar_check
    @DrawableRes val CheckCircle: Int = R.drawable.ic_solar_check_circle
    @DrawableRes val Circle: Int = R.drawable.ic_solar_circle

    @DrawableRes val ChevronLeft: Int = R.drawable.ic_solar_chevron_left
    @DrawableRes val ChevronRight: Int = R.drawable.ic_solar_chevron_right
    @DrawableRes val ChevronDown: Int = R.drawable.ic_solar_chevron_down
    @DrawableRes val ChevronUp: Int = R.drawable.ic_solar_chevron_up
    @DrawableRes val ArrowUp: Int = R.drawable.ic_solar_arrow_up
    @DrawableRes val ArrowDown: Int = R.drawable.ic_solar_arrow_down
    @DrawableRes val ArrowRightUp: Int = R.drawable.ic_solar_arrow_right_up
    @DrawableRes val ArrowLeftDown: Int = R.drawable.ic_solar_arrow_left_down
    @DrawableRes val Transfer: Int = R.drawable.ic_solar_transfer
    @DrawableRes val SortVertical: Int = R.drawable.ic_solar_sort_vertical
    @DrawableRes val Filter: Int = R.drawable.ic_solar_filter
    @DrawableRes val Reorder: Int = R.drawable.ic_solar_reorder
    @DrawableRes val Search: Int = R.drawable.ic_solar_search
    @DrawableRes val Eye: Int = R.drawable.ic_solar_eye
    @DrawableRes val EyeClosed: Int = R.drawable.ic_solar_eye_closed
    @DrawableRes val Fire: Int = R.drawable.ic_solar_fire
    @DrawableRes val Star: Int = R.drawable.ic_solar_star
    @DrawableRes val Stars: Int = R.drawable.ic_solar_stars
    @DrawableRes val ChatMoney: Int = R.drawable.ic_solar_chat_money
    @DrawableRes val Card: Int = R.drawable.ic_solar_card
    @DrawableRes val Card2: Int = R.drawable.ic_solar_card_2
    @DrawableRes val Banknote: Int = R.drawable.ic_solar_banknote
    @DrawableRes val Bank: Int = R.drawable.ic_solar_bank
    @DrawableRes val Calendar: Int = R.drawable.ic_solar_calendar
    @DrawableRes val CalendarMark: Int = R.drawable.ic_solar_calendar_mark
    @DrawableRes val List: Int = R.drawable.ic_solar_list
    @DrawableRes val Settings: Int = R.drawable.ic_solar_settings
    @DrawableRes val Lock: Int = R.drawable.ic_solar_lock
    @DrawableRes val Key: Int = R.drawable.ic_solar_key
    @DrawableRes val Shield: Int = R.drawable.ic_solar_shield
    @DrawableRes val ShieldCheck: Int = R.drawable.ic_solar_shield_check
    @DrawableRes val Fingerprint: Int = R.drawable.ic_solar_fingerprint
    @DrawableRes val Pattern: Int = R.drawable.ic_solar_pattern
    @DrawableRes val Global: Int = R.drawable.ic_solar_global
    @DrawableRes val Letter: Int = R.drawable.ic_solar_letter
    @DrawableRes val Tag: Int = R.drawable.ic_solar_tag
    @DrawableRes val Gift: Int = R.drawable.ic_solar_gift
    @DrawableRes val Bell: Int = R.drawable.ic_solar_bell
    @DrawableRes val BellRing: Int = R.drawable.ic_solar_bell_ring
    @DrawableRes val Refresh: Int = R.drawable.ic_solar_refresh
    @DrawableRes val Restart: Int = R.drawable.ic_solar_restart
    @DrawableRes val Trash: Int = R.drawable.ic_solar_trash
    @DrawableRes val Edit: Int = R.drawable.ic_solar_edit
    @DrawableRes val Backspace: Int = R.drawable.ic_solar_backspace
    @DrawableRes val Power: Int = R.drawable.ic_solar_power
    @DrawableRes val Logout: Int = R.drawable.ic_solar_logout
    @DrawableRes val Undo: Int = R.drawable.ic_solar_undo
    @DrawableRes val Camera: Int = R.drawable.ic_solar_camera
    @DrawableRes val Gallery: Int = R.drawable.ic_solar_gallery
    @DrawableRes val Box: Int = R.drawable.ic_solar_box
    @DrawableRes val Layers: Int = R.drawable.ic_solar_layers
    @DrawableRes val MoreDots: Int = R.drawable.ic_solar_more_dots
    @DrawableRes val Document: Int = R.drawable.ic_solar_document

    // Categories & Misc
    @DrawableRes val Food: Int = R.drawable.ic_solar_food
    @DrawableRes val Car: Int = R.drawable.ic_solar_car
    @DrawableRes val Repeat: Int = R.drawable.ic_solar_repeat
    @DrawableRes val Heart: Int = R.drawable.ic_solar_heart
    @DrawableRes val Fashion: Int = R.drawable.ic_solar_fashion
    @DrawableRes val Plane: Int = R.drawable.ic_solar_plane
    @DrawableRes val Wifi: Int = R.drawable.ic_solar_wifi
    @DrawableRes val Movie: Int = R.drawable.ic_solar_movie
    @DrawableRes val Music: Int = R.drawable.ic_solar_music
    @DrawableRes val PlayCircle: Int = R.drawable.ic_solar_play_circle
    @DrawableRes val Bot: Int = R.drawable.ic_solar_bot
    @DrawableRes val Cloud: Int = R.drawable.ic_solar_cloud
    @DrawableRes val Bolt: Int = R.drawable.ic_solar_bolt
    @DrawableRes val Waterdrop: Int = R.drawable.ic_solar_waterdrop
    @DrawableRes val Smartphone: Int = R.drawable.ic_solar_smartphone
    @DrawableRes val Tv: Int = R.drawable.ic_solar_tv
    @DrawableRes val Dumbbell: Int = R.drawable.ic_solar_dumbbell
    @DrawableRes val Laptop: Int = R.drawable.ic_solar_laptop
    @DrawableRes val Umbrella: Int = R.drawable.ic_solar_umbrella
    @DrawableRes val Target: Int = R.drawable.ic_solar_target
    @DrawableRes val MedicalKit: Int = R.drawable.ic_solar_medical_kit
    @DrawableRes val Bag: Int = R.drawable.ic_solar_bag
}

@Composable
fun SolarIcon(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    Icon(
        painter = painterResource(id = iconRes),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint
    )
}
