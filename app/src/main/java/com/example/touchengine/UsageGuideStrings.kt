package com.example.touchengine

/** 使用教程的文字；手势说明必须与 TouchEngineUI.JoystickUI 的实际行为一致。 */
internal data class UsageGuideStrings(
    val title: String,
    val steps: List<GuideStep>,
    /** 每一步示意图下方的短标签，数量与该步的图一致。 */
    val captions: List<List<String>>,
    val gestures: List<GuideStep>,
    val helpTitle: String,
    val help: List<GuideStep>,
    val practice: String
) {
    companion object {
        fun forLanguage(language: AppLanguage): UsageGuideStrings = when (language) {
            AppLanguage.CHINESE -> chinese
            AppLanguage.JAPANESE -> japanese
            AppLanguage.ENGLISH -> english
        }

        private val chinese = UsageGuideStrings(
            title = "摇杆使用教程",
            steps = listOf(
                GuideStep("认识摇杆", "开启无障碍，并打开首页的总服务开关后，屏幕上会出现这个圆形摇杆。拇指放在中间的小球上，就能控制整个屏幕。"),
                GuideStep("拖动，选择目标", "往想去的方向短拨一下，选中框移动一格。往一个方向按住不放，会连续移动，越来越快。"),
                GuideStep("松手，再点一下", "松手后小球变绿，选中框下方出现一条倒计时细线。6 秒内点一下摇杆，就会点击选中的目标。细线走完会取消选择，重新拖动即可。"),
                GuideStep("滑动页面", "选到屏幕边缘的目标后，继续往同一方向推住，倒计时走完页面就会滑动。一直推住会继续上下滑动，松手就停。在桌面等可以左右翻页的地方，左右推住也能翻页。"),
                GuideStep("返回和回桌面", "没有选中目标时，点一下摇杆是返回，快速连点两下是回到桌面。小球是绿色时，点一下是确认点击，不是返回。"),
                GuideStep("移动摇杆", "按住摇杆约半秒，等小球变黄，再拖到顺手的位置。放在屏幕左右边缘会自动收起一半，点一下就会回来。"),
                GuideStep("去桌面练一练", "试试用摇杆选中一个应用，松手，再点一下打开它；然后点一下返回。熟悉后就可以在各个应用里使用了。")
            ),
            captions = listOf(
                listOf("中间的小球用来操作"),
                listOf("短拨：移动一格", "按住：连续移动"),
                listOf("松手：小球变绿", "点一下：完成点击"),
                listOf("推住边缘不放", "页面开始滑动"),
                listOf("点一下：返回", "连点两下：回桌面"),
                listOf("按住半秒变黄", "拖到新位置", "靠边收起一半"),
                emptyList()
            ),
            gestures = listOf(
                GuideStep("拖动", "选择目标"),
                GuideStep("松手后点一下", "点击目标"),
                GuideStep("在边缘推住", "滑动或翻页"),
                GuideStep("点一下（未选中）", "返回"),
                GuideStep("连点两下（未选中）", "回到桌面"),
                GuideStep("按住再拖动", "移动摇杆")
            ),
            helpTitle = "遇到问题？",
            help = listOf(
                GuideStep("点了摇杆，变成了返回", "倒计时已经结束，选择被取消了。重新拖动选中目标，在小球还是绿色时点一下。"),
                GuideStep("拖动时没有出现选中框", "刚打开的页面需要一点时间识别，等一会儿再拖。也请确认首页的总服务开关已经打开。"),
                GuideStep("屏幕上的框太多", "到“高级”关闭“显示识别框”，只会保留当前选中目标的框。"),
                GuideStep("选中框看不清", "到“外观”更换焦点框的颜色，或把边框调粗。"),
                GuideStep("摇杆挡住了内容", "按住半秒后拖到别处，或到“外观”调整大小和透明度。"),
                GuideStep("锁屏后摇杆不见了", "这是正常的，解锁后会自动出现。")
            ),
            practice = "去桌面练习"
        )

        private val japanese = UsageGuideStrings(
            title = "ジョイスティックの使い方",
            steps = listOf(
                GuideStep("ジョイスティックとは", "ユーザー補助を有効にし、ホームのサービススイッチをオンにすると、この丸いジョイスティックが表示されます。中央のボールに親指を置くだけで、画面全体を操作できます。"),
                GuideStep("ドラッグして選ぶ", "行きたい方向へ短く倒すと、選択枠が 1 つ移動します。倒したままにすると続けて移動し、だんだん速くなります。"),
                GuideStep("離して、1 回タップ", "指を離すとボールが緑になり、選択枠の下に細いカウントダウン線が出ます。6 秒以内にジョイスティックを 1 回タップすると、選んだ対象をタップします。線が消えると選択は解除されるので、もう一度ドラッグしてください。"),
                GuideStep("画面をスクロールする", "画面の端の対象を選んだら、同じ方向へ倒し続けます。カウントダウンが終わると画面が動きます。倒している間は上下のスクロールが続き、離すと止まります。ホーム画面など左右にめくれる画面では、左右に倒し続けるとページをめくれます。"),
                GuideStep("戻る・ホームへ", "何も選んでいないときは、1 回タップで「戻る」、素早く 2 回タップで「ホーム」です。ボールが緑のときの 1 回タップは「戻る」ではなく、選択の確定になります。"),
                GuideStep("位置を動かす", "約 0.5 秒長押しし、ボールが黄色になったら使いやすい位置へドラッグします。画面の左右の端に置くと半分隠れ、1 回タップすると戻ります。"),
                GuideStep("ホーム画面で練習", "アプリを 1 つ選び、指を離してから 1 回タップして開いてみましょう。その後、1 回タップで戻ります。慣れたら、いろいろなアプリで使ってみてください。")
            ),
            captions = listOf(
                listOf("中央のボールで操作"),
                listOf("短く倒す：\n1 つ移動", "倒し続ける：\n連続移動"),
                listOf("離す：\nボールが緑に", "1 回タップ：\n確定"),
                listOf("端で倒し続ける", "画面が動く"),
                listOf("1 回タップ：\n戻る", "2 回タップ：\nホーム"),
                listOf("長押しで\n黄色に", "好きな\n位置へ", "端で\n半分隠れる"),
                emptyList()
            ),
            gestures = listOf(
                GuideStep("ドラッグ", "対象を選ぶ"),
                GuideStep("離して 1 回タップ", "対象をタップ"),
                GuideStep("端で倒し続ける", "スクロール"),
                GuideStep("1 回タップ（未選択）", "戻る"),
                GuideStep("2 回タップ（未選択）", "ホームへ"),
                GuideStep("長押ししてドラッグ", "位置を変える")
            ),
            helpTitle = "困ったときは",
            help = listOf(
                GuideStep("タップしたら前の画面に戻った", "カウントダウンが終わり、選択が解除されています。もう一度ドラッグして選び、ボールが緑の間にタップしてください。"),
                GuideStep("ドラッグしても選択枠が出ない", "開いたばかりの画面は認識に少し時間がかかります。少し待ってからドラッグしてください。ホームのサービススイッチがオンになっているかも確認してください。"),
                GuideStep("画面の枠が多すぎる", "「詳細」で「認識枠を表示」をオフにすると、選択中の対象の枠だけが残ります。"),
                GuideStep("選択枠が見にくい", "「外観」で選択枠の色を変えるか、枠を太くしてください。"),
                GuideStep("ジョイスティックが邪魔になる", "長押しして別の場所へ動かすか、「外観」でサイズや不透明度を調整してください。"),
                GuideStep("ロック画面で消える", "正常な動作です。ロックを解除すると自動的に表示されます。")
            ),
            practice = "ホーム画面で練習"
        )

        private val english = UsageGuideStrings(
            title = "How to use the joystick",
            steps = listOf(
                GuideStep("Meet the joystick", "Once accessibility is on and the main service switch on Home is on, this round joystick appears. Rest your thumb on the ball in the middle to control the whole screen."),
                GuideStep("Drag to select", "Flick toward where you want to go to move the selection box one step. Hold in a direction to keep moving, faster and faster."),
                GuideStep("Let go, then tap once", "When you let go, the ball turns green and a thin countdown line appears under the box. Tap the joystick within 6 seconds to tap the selected item. If the line runs out, the selection is cancelled; just drag again."),
                GuideStep("Scroll the page", "With an item at the screen edge selected, keep holding in the same direction. When the countdown ends, the page moves. Vertical scrolling continues while you hold and stops when you let go. Where pages flip sideways, such as the home screen, hold left or right to flip."),
                GuideStep("Back and Home", "With nothing selected, tap once to go back, or tap twice quickly to go to the home screen. When the ball is green, one tap confirms your selection instead."),
                GuideStep("Move the joystick", "Press and hold for about half a second until the ball turns yellow, then drag it where you like. At the left or right edge it tucks halfway off screen; tap once to bring it back."),
                GuideStep("Practice on the home screen", "Select an app with the joystick, let go, and tap once to open it. Then tap once to go back. Once it feels natural, use it in any app.")
            ),
            captions = listOf(
                listOf("Use the ball in the middle"),
                listOf("Flick: one step", "Hold: keep moving"),
                listOf("Let go: green ball", "Tap once: confirm"),
                listOf("Hold at the edge", "The page moves"),
                listOf("One tap: back", "Two taps: home"),
                listOf("Hold until yellow", "Drag it away", "Tucks in at edge"),
                emptyList()
            ),
            gestures = listOf(
                GuideStep("Drag", "Select an item"),
                GuideStep("Let go, tap once", "Tap the item"),
                GuideStep("Hold at the edge", "Scroll or flip"),
                GuideStep("One tap (none selected)", "Back"),
                GuideStep("Two taps (none selected)", "Home screen"),
                GuideStep("Hold, then drag", "Move joystick")
            ),
            helpTitle = "Having trouble?",
            help = listOf(
                GuideStep("My tap went back instead", "The countdown had ended and the selection was cancelled. Drag to select again and tap while the ball is still green."),
                GuideStep("No selection box when I drag", "A newly opened page takes a moment to recognize. Wait briefly, then drag. Also check that the main service switch on Home is on."),
                GuideStep("Too many boxes on screen", "In Advanced, turn off “Show recognition boxes”. Only the box around the selected item stays."),
                GuideStep("The selection box is hard to see", "In Appearance, change the focus box color or make its border thicker."),
                GuideStep("The joystick is in the way", "Press and hold, then drag it elsewhere, or adjust its size and opacity in Appearance."),
                GuideStep("It disappears on the lock screen", "This is normal. It comes back when you unlock the phone.")
            ),
            practice = "Practice on home screen"
        )
    }
}
