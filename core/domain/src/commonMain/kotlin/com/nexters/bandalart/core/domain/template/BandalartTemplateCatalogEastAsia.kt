/*
 * Copyright 2026 easyhooon
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.nexters.bandalart.core.domain.template

internal val englishTemplates: List<BandalartTemplate> =
    listOf(
        BandalartTemplate(
            id = BandalartTemplateId.NEW_YEAR_GOALS_V1,
            title = "New Year Goals",
            summary = "Health, challenges, people & journal",
            profileEmoji = "🎯",
            subGoals =
                listOf(
                    subGoal("Health", "Get a health checkup", "Visit the dentist", "Quit one bad habit"),
                    subGoal(
                        "Challenges",
                        "Write a bucket list",
                        "Complete one bucket item",
                        "Start a new hobby",
                        "Try something new",
                        "Take a solo trip",
                    ),
                    subGoal("Relationships", "Call family", "Make plans with friends", "Say thank you more", "Write a handwritten note"),
                    subGoal("Journal", "Pick a word of the year", "Take monthly photos", "Review the year", "Write to future me"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.JOB_PREPARATION_V1,
            title = "Job Preparation",
            summary = "From strategy to interviews",
            profileEmoji = "💼",
            subGoals =
                listOf(
                    subGoal("Job Strategy", "Choose target roles", "List target companies", "Track deadlines"),
                    subGoal("Documents", "Update resume", "Draft cover letter", "Review portfolio"),
                    subGoal("Core Skills", "Study key skills", "Practice sample tasks", "Organize stories"),
                    subGoal("Interviews", "Prepare key answers", "Do mock interviews", "Prepare questions"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.WORKOUT_HABIT_V1,
            title = "Exercise Habits",
            summary = "Training, recovery & tracking",
            profileEmoji = "💪",
            subGoals =
                listOf(
                    subGoal("Workout Plan", "Set weekly target", "Block workout time", "Pack gym clothes"),
                    subGoal("Strength", "Lower body workout", "Upper body workout", "Core workout"),
                    subGoal("Cardio", "Walk or run", "Log heart rate", "Check weekly distance"),
                    subGoal("Recovery", "Stretch daily", "Keep sleep schedule", "Log body condition"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.STUDY_PLAN_V1,
            title = "Study Plan",
            summary = "Goals, concepts, review & practice",
            profileEmoji = "📚",
            subGoals =
                listOf(
                    subGoal("Goal Setup", "Check exam date", "Divide study scope", "Set weekly targets"),
                    subGoal("Concepts", "Read textbook once", "Summarize key points", "Mark unclear topics"),
                    subGoal("Review", "Keep error notes", "Do weekly review", "Check memorized notes"),
                    subGoal("Practice", "Solve past exams", "Take timed tests", "Fix weak areas"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.MONEY_HABIT_V1,
            title = "Money Habits",
            summary = "Budget, saving & investing",
            profileEmoji = "💰",
            subGoals =
                listOf(
                    subGoal("Budgeting", "Set monthly budget", "Review fixed costs", "Log weekly spending"),
                    subGoal("Saving", "Set savings goal", "Set up auto-transfer", "Build emergency fund"),
                    subGoal("Investing", "Define investing rules", "Study target assets", "Check risk level"),
                    subGoal("Check-ins", "Monthly closing", "Record net worth", "Adjust next month"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.TRAVEL_PLAN_V1,
            title = "Travel Planning",
            summary = "Itinerary, bookings, packing & prep",
            profileEmoji = "🧳",
            subGoals =
                listOf(
                    subGoal("Itinerary", "Set travel dates", "Save places to visit", "Plan daily route"),
                    subGoal("Bookings", "Book transport", "Book lodging", "Check entry tickets"),
                    subGoal("Packing", "Essential documents", "Clothes & toiletries", "Chargers & adapters"),
                    subGoal("Local Prep", "Budget & currency", "Check local transit", "Save emergency contacts"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HEALTHY_EATING_V1,
            title = "Healthy Eating",
            summary = "Meals, groceries, water & tracking",
            profileEmoji = "🥗",
            subGoals =
                listOf(
                    subGoal("Meal Plan", "Plan weekly meals", "Set meal times", "Limit dining out"),
                    subGoal("Shop & Cook", "Write grocery list", "Prep veggie sides", "Pack lunch"),
                    subGoal("Cut Back", "Less sugary drinks", "Less late-night snacks", "Less delivery food"),
                    subGoal("Daily Care", "Drink water often", "Log daily meals", "Review weekly habits"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.READING_HABIT_V1,
            title = "Reading Habit",
            summary = "Picking books, notes & sharing",
            profileEmoji = "📖",
            subGoals =
                listOf(
                    subGoal("Pick Books", "Make a reading list", "Pick book of the month", "Visit the library"),
                    subGoal("Reading Time", "Read 20 min daily", "Read before bed", "Read while commuting"),
                    subGoal("Notes", "Save great quotes", "Write one-line review", "Update finished list"),
                    subGoal("Sharing", "Recommend a book", "Join a book club", "Discuss thoughts"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HOME_ORGANIZING_V1,
            title = "Home Organizing",
            summary = "Declutter, store, clean & maintain",
            profileEmoji = "🧹",
            subGoals =
                listOf(
                    subGoal("Declutter", "Donate unused clothes", "Check expiry dates", "Sell unused items"),
                    subGoal("Storage", "Assign item spots", "Tidy one drawer daily", "Add labels"),
                    subGoal("Cleaning", "Clean bathroom", "Clean fridge", "Wipe window frames"),
                    subGoal("Maintenance", "Tidy 10 min daily", "One in, one out", "Seasonal checkup"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.DAILY_ROUTINE_V1,
            title = "Daily Routine",
            summary = "Steady rhythm from morning to night",
            profileEmoji = "⏰",
            subGoals =
                listOf(
                    subGoal("Morning", "Wake at the same time", "Make the bed", "Set today's tasks"),
                    subGoal("Daytime", "Do top task first", "Walk after lunch", "Take short breaks"),
                    subGoal("Evening", "Wash dishes right away", "Prep for tomorrow", "Reflect on the day"),
                    subGoal("Sleep", "No phone before bed", "Dim the bedroom", "Take a warm shower"),
                ),
        ),
    )

internal val japaneseTemplates: List<BandalartTemplate> =
    listOf(
        BandalartTemplate(
            id = BandalartTemplateId.NEW_YEAR_GOALS_V1,
            title = "新年の目標",
            summary = "健康・挑戦・人間関係・記録をバランスよく",
            profileEmoji = "🎯",
            subGoals =
                listOf(
                    subGoal("健康", "健康診断を受ける", "歯科検診を受ける", "悪い習慣を1つやめる"),
                    subGoal("挑戦", "やりたいことリスト作成", "リストを1つ叶える", "新しい趣味を始める", "未経験のことに挑戦", "一人旅に行く"),
                    subGoal("人間関係", "家族に連絡する", "友人と予定を立てる", "感謝を伝える", "手紙を1通書く"),
                    subGoal("記録", "今年の漢字を決める", "毎月写真を残す", "年末に振り返る", "1年後の自分へ手紙"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.JOB_PREPARATION_V1,
            title = "就職準備",
            summary = "応募戦略から面接対策まで",
            profileEmoji = "💼",
            subGoals =
                listOf(
                    subGoal("応募戦略", "希望職種を決める", "企業リストを作る", "応募日程を整理する"),
                    subGoal("書類準備", "履歴書を更新する", "自己PRの下書き", "ポートフォリオ確認"),
                    subGoal("実力対策", "必須スキルを学ぶ", "課題テストの練習", "経験エピソード整理"),
                    subGoal("面接対策", "想定質問の回答作成", "模擬面接をする", "企業別の逆質問準備"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.WORKOUT_HABIT_V1,
            title = "運動習慣",
            summary = "運動・回復・記録をコツコツ継続",
            profileEmoji = "💪",
            subGoals =
                listOf(
                    subGoal("運動計画", "週の回数を決める", "運動時間を確保する", "ウェアを前日準備"),
                    subGoal("筋トレ", "下半身トレーニング", "上半身トレーニング", "体幹トレーニング"),
                    subGoal("有酸素運動", "歩くか走る", "心拍数を記録する", "週の距離を確認する"),
                    subGoal("回復習慣", "ストレッチをする", "睡眠時間を守る", "体調を記録する"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.STUDY_PLAN_V1,
            title = "学習計画",
            summary = "目標設定から復習・実戦演習まで",
            profileEmoji = "📚",
            subGoals =
                listOf(
                    subGoal("目標設計", "試験日を確認する", "学習範囲を分ける", "週の目標を決める"),
                    subGoal("基礎学習", "教材を1周読む", "重要ポイントを整理", "不明点に印をつける"),
                    subGoal("復習", "間違いノート作成", "週次復習をする", "暗記事項をチェック"),
                    subGoal("実戦演習", "過去問を解く", "時間を測って解く", "弱点を補強する"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.MONEY_HABIT_V1,
            title = "お金の習慣",
            summary = "予算・貯蓄・投資をひと目で管理",
            profileEmoji = "💰",
            subGoals =
                listOf(
                    subGoal("予算管理", "月の予算を決める", "固定費を見直す", "週の支出を記録する"),
                    subGoal("貯蓄", "貯蓄目標を決める", "自動積立を設定する", "生活防衛費を作る"),
                    subGoal("投資学習", "投資ルールを決める", "関心資産を学ぶ", "リスク許容度を確認"),
                    subGoal("定期点検", "月末の収支集計", "資産状況を記録する", "翌月の計画を調整"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.TRAVEL_PLAN_V1,
            title = "旅行の準備",
            summary = "日程・予約・持ち物・現地準備",
            profileEmoji = "🧳",
            subGoals =
                listOf(
                    subGoal("日程計画", "旅行期間を決める", "行きたい場所を保存", "移動ルートを整理"),
                    subGoal("予約", "交通手段を予約", "宿泊先を予約", "チケットを確認"),
                    subGoal("持ち物", "必要書類を準備", "衣類と洗面用具", "充電器と変換プラグ"),
                    subGoal("現地準備", "予算と両替を確認", "現地交通を調べる", "緊急連絡先を保存"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HEALTHY_EATING_V1,
            title = "健康的な食習慣",
            summary = "献立・買い物・水分・記録を整える",
            profileEmoji = "🥗",
            subGoals =
                listOf(
                    subGoal("献立計画", "週の献立を立てる", "食事時間を決める", "外食回数を決める"),
                    subGoal("買い物と料理", "買い物リスト作成", "野菜おかずを作る", "お弁当を準備する"),
                    subGoal("控えること", "甘い飲み物を減らす", "夜食を減らす", "デリバリーを減らす"),
                    subGoal("継続管理", "こまめに水を飲む", "食べたものを記録", "週の食習慣を点検"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.READING_HABIT_V1,
            title = "読書習慣",
            summary = "本選びから記録・共有まで",
            profileEmoji = "📖",
            subGoals =
                listOf(
                    subGoal("本を選ぶ", "読みたい本リスト", "今月の1冊を決める", "図書館に行く"),
                    subGoal("読む時間", "毎日20分読む", "寝る前に読む", "移動中に読む"),
                    subGoal("記録", "好きな一文をメモ", "一行感想を書く", "読了リストを更新"),
                    subGoal("共有", "おすすめ本を紹介", "読書会に参加する", "感想を語り合う"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HOME_ORGANIZING_V1,
            title = "家の片づけ",
            summary = "手放す・収納・掃除・キープ",
            profileEmoji = "🧹",
            subGoals =
                listOf(
                    subGoal("手放す", "着ない服を手放す", "消費期限を確認する", "不用品を売る"),
                    subGoal("収納", "物の定位置を決める", "引き出し1段ずつ整理", "ラベルを貼る"),
                    subGoal("掃除", "浴室を掃除する", "冷蔵庫を掃除する", "窓枠を拭く"),
                    subGoal("維持する", "毎日10分片づける", "1つ買ったら1つ処分", "季節ごとに見直す"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.DAILY_ROUTINE_V1,
            title = "毎日のルーティン",
            summary = "朝から夜まで心地よいリズムで",
            profileEmoji = "⏰",
            subGoals =
                listOf(
                    subGoal("朝", "同じ時間に起きる", "布団を整える", "今日のタスクを決める"),
                    subGoal("昼", "大切な仕事から着手", "昼食後に散歩する", "合間に休憩をとる"),
                    subGoal("夜", "食器をすぐ洗う", "明日の準備をする", "1日を振り返る"),
                    subGoal("睡眠", "寝る前スマホを手放す", "寝室を暗くする", "温かいお風呂に入る"),
                ),
        ),
    )

internal val traditionalChineseTemplates: List<BandalartTemplate> =
    listOf(
        BandalartTemplate(
            id = BandalartTemplateId.NEW_YEAR_GOALS_V1,
            title = "新年目標",
            summary = "兼顧健康、挑戰、人際與記錄",
            profileEmoji = "🎯",
            subGoals =
                listOf(
                    subGoal("健康", "安排健康檢查", "定期牙齒檢查", "戒掉一個壞習慣"),
                    subGoal("挑戰", "寫下人生清單", "完成一項清單目標", "培養一個新興趣", "嘗試沒做過的事", "安排一次獨旅"),
                    subGoal("人際", "主動聯絡家人", "和朋友約見面", "表達感謝心意", "寫一封手寫信"),
                    subGoal("記錄", "選出年度關鍵字", "每月留下一張照片", "年底回顧整理", "寫信給一年後的自己"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.JOB_PREPARATION_V1,
            title = "求職準備",
            summary = "從求職策略到面試一次到位",
            profileEmoji = "💼",
            subGoals =
                listOf(
                    subGoal("投遞策略", "確定目標職務", "整理目標公司清單", "規劃投遞時程"),
                    subGoal("履歷文件", "更新個人履歷", "撰寫自傳草稿", "檢查作品集"),
                    subGoal("實力累積", "加強核心能力", "練習常見考題", "整理經歷案例"),
                    subGoal("面試準備", "準備常見問題回答", "進行模擬面試", "準備公司提問"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.WORKOUT_HABIT_V1,
            title = "運動習慣",
            summary = "穩定累積運動、恢復與記錄",
            profileEmoji = "💪",
            subGoals =
                listOf(
                    subGoal("運動計畫", "訂定每週次數", "保留運動時間", "提前準備運動服"),
                    subGoal("肌力訓練", "下肢訓練", "上肢訓練", "核心訓練"),
                    subGoal("有氧運動", "健走或慢跑", "記錄心率變化", "追蹤每週距離"),
                    subGoal("恢復習慣", "運動後伸展", "維持規律睡眠", "記錄身體狀態"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.STUDY_PLAN_V1,
            title = "學習計畫",
            summary = "從目標設定到複習與實戰",
            profileEmoji = "📚",
            subGoals =
                listOf(
                    subGoal("目標規劃", "確認考試日期", "拆解學習範圍", "訂定每週目標"),
                    subGoal("觀念學習", "通讀教材一遍", "整理重點筆記", "標記不懂的地方"),
                    subGoal("複習", "建立錯題本", "每週定期複習", "檢查背誦內容"),
                    subGoal("實戰練習", "練習歷屆試題", "計時模擬測驗", "補強弱項單元"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.MONEY_HABIT_V1,
            title = "理財習慣",
            summary = "預算、儲蓄與投資一目了然",
            profileEmoji = "💰",
            subGoals =
                listOf(
                    subGoal("預算管理", "訂定每月預算", "檢視固定支出", "每週記錄花費"),
                    subGoal("儲蓄", "設定存錢目標", "設定自動轉帳", "建立緊急預備金"),
                    subGoal("投資學習", "整理投資原則", "研究關注標的", "檢視風險承受度"),
                    subGoal("定期檢視", "月底收支結算", "記錄資產現況", "調整下月計畫"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.TRAVEL_PLAN_V1,
            title = "旅遊準備",
            summary = "行程、預訂、行李與當地準備",
            profileEmoji = "🧳",
            subGoals =
                listOf(
                    subGoal("規劃行程", "確定旅遊天數", "收藏想去的景點", "順好每日路線"),
                    subGoal("預訂", "預訂交通票券", "預訂住宿飯店", "確認景點門票"),
                    subGoal("打包行李", "必備證件文件", "衣物與盥洗用品", "充電器與轉接頭"),
                    subGoal("當地準備", "預算與換匯", "確認當地交通", "儲存緊急聯絡方式"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HEALTHY_EATING_V1,
            title = "健康飲食",
            summary = "菜單、採買、飲水與記錄",
            profileEmoji = "🥗",
            subGoals =
                listOf(
                    subGoal("飲食規劃", "規劃每週菜單", "固定三餐時間", "控制外食次數"),
                    subGoal("採買料理", "列出採買清單", "備好蔬菜配菜", "準備自帶便當"),
                    subGoal("減少攝取", "少喝含糖飲料", "減少吃宵夜", "減少叫外送"),
                    subGoal("持續管理", "定時補充水分", "記錄每日飲食", "每週檢視飲食習慣"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.READING_HABIT_V1,
            title = "閱讀習慣",
            summary = "從選書到筆記與分享",
            profileEmoji = "📖",
            subGoals =
                listOf(
                    subGoal("選書", "建立想讀書單", "選定本月書籍", "去一趟圖書館"),
                    subGoal("閱讀時間", "每天閱讀20分鐘", "睡前閱讀片刻", "通勤時間閱讀"),
                    subGoal("記錄", "摘錄喜歡句子", "寫下簡短心得", "更新完讀書單"),
                    subGoal("分享", "推薦好書給朋友", "參加讀書會", "聊聊閱讀感想"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HOME_ORGANIZING_V1,
            title = "居家整理",
            summary = "斷捨離、收納、清潔與維持",
            profileEmoji = "🧹",
            subGoals =
                listOf(
                    subGoal("斷捨離", "清出不穿的衣服", "檢查保存期限", "二手轉賣閒置物"),
                    subGoal("收納", "為物品定好位置", "逐格整理抽屜", "貼上分類標籤"),
                    subGoal("清潔", "打掃浴室", "清理冰箱", "擦拭窗框"),
                    subGoal("維持", "每天整理10分鐘", "買一件就清一件", "換季定期檢視"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.DAILY_ROUTINE_V1,
            title = "每日作息",
            summary = "從早到晚建立穩定節奏",
            profileEmoji = "⏰",
            subGoals =
                listOf(
                    subGoal("早晨", "固定時間起床", "整理床鋪", "列出今日待辦"),
                    subGoal("白天", "先處理重要事項", "午餐後散步", "中途適時休息"),
                    subGoal("傍晚", "飯後立刻洗碗", "準備明天物品", "回顧今日進度"),
                    subGoal("睡眠", "睡前遠離手機", "調暗臥室燈光", "洗個熱水澡"),
                ),
        ),
    )

internal val simplifiedChineseTemplates: List<BandalartTemplate> =
    listOf(
        BandalartTemplate(
            id = BandalartTemplateId.NEW_YEAR_GOALS_V1,
            title = "新年目标",
            summary = "兼顾健康、挑战、人际与记录",
            profileEmoji = "🎯",
            subGoals =
                listOf(
                    subGoal("健康", "安排健康体检", "定期口腔检查", "戒掉一个坏习惯"),
                    subGoal("挑战", "写下人生清单", "完成一项清单目标", "培养一个新爱好", "尝试没做过的事", "安排一次独旅"),
                    subGoal("人际", "主动联系家人", "和朋友约见面", "表达感谢心意", "写一封手写信"),
                    subGoal("记录", "选出年度关键词", "每月留下一张照片", "年底复盘回顾", "写信给一年后的自己"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.JOB_PREPARATION_V1,
            title = "求职准备",
            summary = "从投递策略到面试一次搞定",
            profileEmoji = "💼",
            subGoals =
                listOf(
                    subGoal("投递策略", "确定目标岗位", "整理目标公司清单", "规划投递日程"),
                    subGoal("简历材料", "更新个人简历", "撰写求职信初稿", "检查作品集"),
                    subGoal("能力提升", "学习核心技能", "练习常见笔试题", "梳理项目案例"),
                    subGoal("面试准备", "准备高频问题回答", "进行模拟面试", "准备反问问题"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.WORKOUT_HABIT_V1,
            title = "运动习惯",
            summary = "坚持运动、恢复与记录",
            profileEmoji = "💪",
            subGoals =
                listOf(
                    subGoal("运动计划", "定好每周次数", "预留运动时间", "提前备好运动服"),
                    subGoal("力量训练", "下肢训练", "上肢训练", "核心训练"),
                    subGoal("有氧运动", "快走或跑步", "记录心率数据", "查看每周距离"),
                    subGoal("恢复习惯", "运动后拉伸", "保证规律睡眠", "记录身体状态"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.STUDY_PLAN_V1,
            title = "学习计划",
            summary = "从目标规划到复习与实战",
            profileEmoji = "📚",
            subGoals =
                listOf(
                    subGoal("目标规划", "确认考试日期", "拆分学习范围", "设定每周目标"),
                    subGoal("基础学习", "通读教材一遍", "整理核心笔记", "标记不懂之处"),
                    subGoal("复习", "整理错题本", "每周定期复习", "检查背诵内容"),
                    subGoal("实战练习", "刷历年真题", "限时模拟测试", "补齐薄弱环节"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.MONEY_HABIT_V1,
            title = "理财习惯",
            summary = "预算、储蓄与投资一目了然",
            profileEmoji = "💰",
            subGoals =
                listOf(
                    subGoal("预算管理", "制定每月预算", "核对固定开支", "每周记录支出"),
                    subGoal("储蓄", "设定存钱目标", "设置自动转账", "备好应急资金"),
                    subGoal("投资学习", "梳理投资原则", "研究关注资产", "评估风险承受力"),
                    subGoal("定期复盘", "月底收支总结", "记录资产状况", "调整下月计划"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.TRAVEL_PLAN_V1,
            title = "旅行准备",
            summary = "行程、预订、行李与当地准备",
            profileEmoji = "🧳",
            subGoals =
                listOf(
                    subGoal("规划行程", "确定出行天数", "收藏想去的地点", "理顺每日路线"),
                    subGoal("预订", "预订交通票务", "预订住宿酒店", "确认景点门票"),
                    subGoal("打包行李", "必备证件材料", "衣物和洗漱用品", "充电器和转换头"),
                    subGoal("当地准备", "预算与换汇", "了解当地交通", "保存紧急联系方式"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HEALTHY_EATING_V1,
            title = "健康饮食",
            summary = "食谱、采购、饮水与记录",
            profileEmoji = "🥗",
            subGoals =
                listOf(
                    subGoal("饮食计划", "规划每周食谱", "固定三餐时间", "控制外食次数"),
                    subGoal("采购做饭", "列好采购清单", "准备蔬菜配菜", "自带健康便当"),
                    subGoal("减少摄入", "少喝含糖饮料", "减少吃夜宵", "减少点外卖"),
                    subGoal("日常管理", "勤喝温水", "记录每日饮食", "每周复盘饮食习惯"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.READING_HABIT_V1,
            title = "阅读习惯",
            summary = "从选书到记录与分享",
            profileEmoji = "📖",
            subGoals =
                listOf(
                    subGoal("选书", "建立想读书单", "定好本月书目", "去一趟图书馆"),
                    subGoal("阅读时间", "每天阅读20分钟", "睡前阅读片刻", "通勤路上阅读"),
                    subGoal("记录", "摘抄好句子", "写一句读后感", "更新已读书单"),
                    subGoal("分享", "推荐一本好书", "参加读书会", "交流阅读感受"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HOME_ORGANIZING_V1,
            title = "居家整理",
            summary = "断舍离、收纳、清洁与保持",
            profileEmoji = "🧹",
            subGoals =
                listOf(
                    subGoal("断舍离", "清理不穿的衣服", "检查保质期", "转卖闲置物品"),
                    subGoal("收纳", "给物品定好位置", "逐格整理抽屉", "贴上分类标签"),
                    subGoal("清洁", "打扫卫生间", "清理冰箱", "擦拭窗框"),
                    subGoal("保持", "每天收拾10分钟", "买一件清一件", "换季定期检查"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.DAILY_ROUTINE_V1,
            title = "每日作息",
            summary = "从早到晚保持规律节奏",
            profileEmoji = "⏰",
            subGoals =
                listOf(
                    subGoal("早晨", "固定时间起床", "整理床铺", "定好今日待办"),
                    subGoal("白天", "先做重要事项", "午饭后散步", "中途适当休息"),
                    subGoal("傍晚", "饭后及时洗碗", "准备明天物品", "复盘今天收获"),
                    subGoal("睡眠", "睡前远离手机", "调暗卧室灯光", "洗个热水澡"),
                ),
        ),
    )
