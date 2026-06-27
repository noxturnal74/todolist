package com.example.util

import java.util.Locale

object Localization {
    fun getString(key: String, lang: String): String {
        return translations[key]?.get(lang) ?: translations[key]?.get("id") ?: key
    }

    fun getLocale(lang: String): Locale {
        return when (lang) {
            "en" -> Locale("en", "US")
            "zh" -> Locale("zh", "CN")
            "ko" -> Locale("ko", "KR")
            else -> Locale("id", "ID")
        }
    }

    private val translations = mapOf(
        "splash_tagline" to mapOf(
            "id" to "Rencana Harian & Target Anda",
            "en" to "Your Daily Plans & Targets",
            "zh" to "您的每日计划与目标",
            "ko" to "당신의 일일 계획 및 목표"
        ),
        "nav_home" to mapOf(
            "id" to "Beranda",
            "en" to "Home",
            "zh" to "首页",
            "ko" to "홈"
        ),
        "nav_calendar" to mapOf(
            "id" to "Kalender",
            "en" to "Calendar",
            "zh" to "日历",
            "ko" to "캘린더"
        ),
        "nav_statistics" to mapOf(
            "id" to "Statistik",
            "en" to "Statistics",
            "zh" to "统计",
            "ko" to "통계"
        ),
        "nav_profile" to mapOf(
            "id" to "Profil",
            "en" to "Profile",
            "zh" to "我",
            "ko" to "프로필"
        ),
        "greeting" to mapOf(
            "id" to "Halo",
            "en" to "Hello",
            "zh" to "你好",
            "ko" to "안녕하세요"
        ),
        "tasks_completed_prefix" to mapOf(
            "id" to " Tugas Berhasil",
            "en" to " Tasks Completed",
            "zh" to "个任务已完成",
            "ko" to "개의 작업 완료됨"
        ),
        "filter_today" to mapOf(
            "id" to "Hari ini",
            "en" to "Today",
            "zh" to "今天",
            "ko" to "오늘"
        ),
        "filter_tomorrow" to mapOf(
            "id" to "Besok",
            "en" to "Tomorrow",
            "zh" to "明天",
            "ko" to "내일"
        ),
        "filter_week" to mapOf(
            "id" to "Minggu ini",
            "en" to "This Week",
            "zh" to "本周",
            "ko" to "이번 주"
        ),
        "filter_all" to mapOf(
            "id" to "Semua",
            "en" to "All",
            "zh" to "全部",
            "ko" to "전체"
        ),
        "filter_archive" to mapOf(
            "id" to "Arsip",
            "en" to "Archive",
            "zh" to "归档",
            "ko" to "보관함"
        ),
        "search_placeholder" to mapOf(
            "id" to "Cari tugas harian...",
            "en" to "Search daily tasks...",
            "zh" to "搜索每日任务...",
            "ko" to "일일 작업 검색..."
        ),
        "search_no_results_title" to mapOf(
            "id" to "Pencarian Tidak Ditemukan",
            "en" to "No Search Results",
            "zh" to "未找到搜索结果",
            "ko" to "검색 결과 없음"
        ),
        "search_no_results_sub" to mapOf(
            "id" to "Tidak ada tugas harian yang cocok dengan kata kunci pencarian Anda.",
            "en" to "No tasks matched your search query.",
            "zh" to "没有符合您搜索条件的工作任务。",
            "ko" to "검색 조건에 맞는 작업이 없습니다."
        ),
        "search_clear_btn" to mapOf(
            "id" to "Hapus Pencarian",
            "en" to "Clear Search",
            "zh" to "清除搜索",
            "ko" to "검색 지우기"
        ),
        "search_results_found" to mapOf(
            "id" to "%d tugas ditemukan",
            "en" to "%d tasks found",
            "zh" to "找到 %d 个任务",
            "ko" to "%d개의 작업 발견"
        ),
        "no_tasks" to mapOf(
            "id" to "Tidak ada tugas harian untuk kriteria ini.",
            "en" to "No daily tasks for this criteria.",
            "zh" to "没有符合此条件的目标任务。",
            "ko" to "이 조건에 대한 일일 작업이 없습니다."
        ),
        "voice_dictation_fallback" to mapOf(
            "id" to "Fitur input suara tidak didukung di perangkat ini",
            "en" to "Voice input feature is not supported on this device",
            "zh" to "此设备不支持语音输入功能",
            "ko" to "이 기기에서는 음성 입력 기능이 지원되지 않습니다"
        ),
        "voice_dictation_prompt" to mapOf(
            "id" to "Diktekan tugas baru Anda...",
            "en" to "Dictate your new task...",
            "zh" to "口述您的新任务...",
            "ko" to "새 작업을 말해보세요..."
        ),
        "empty_tasks_title" to mapOf(
            "id" to "Hari Bersih, Pikiran Jernih",
            "en" to "Clear Mind, Clear Day",
            "zh" to "轻松的一天，清晰的心情",
            "ko" to "맑은 하루, 깨끗한 마음"
        ),
        "empty_tasks_subtitle" to mapOf(
            "id" to "Semua tugas harian Anda telah diselesaikan. Mari rencanakan agenda baru untuk memulai hari Anda!",
            "en" to "All your tasks for today are complete. Let's design some new targets to start your day!",
            "zh" to "今天的所有任务均已完成。让我们规划一些新目标来开始新的一天！",
            "ko" to "오늘의 모든 작업이 완료되었습니다. 하루를 시작할 새로운 목표를 세워보세요!"
        ),
        "empty_archive_title" to mapOf(
            "id" to "Arsip Masih Kosong",
            "en" to "Archive is Empty",
            "zh" to "归档还是空的",
            "ko" to "보관함이 비어 있습니다"
        ),
        "empty_archive_subtitle" to mapOf(
            "id" to "Selesaikan tugas harian Anda, tugas yang telah selesai akan dipindahkan ke sini secara otomatis.",
            "en" to "Complete your daily tasks, and they will be automatically archived here.",
            "zh" to "完成您的每日任务，完成后它们将自动移动到此处。",
            "ko" to "일일 작업을 완료하면 완료된 작업이 여기에 자동으로 보관됩니다."
        ),
        "empty_tasks_cta" to mapOf(
            "id" to "Buat Tugas Baru",
            "en" to "Create a New Task",
            "zh" to "创建新任务",
            "ko" to "새 작업 추가하기"
        ),
        "export_csv" to mapOf(
            "id" to "Ekspor CSV",
            "en" to "Export CSV",
            "zh" to "导出 CSV",
            "ko" to "CSV 내보내기"
        ),
        "export_success" to mapOf(
            "id" to "Berhasil mengekspor CSV harian!",
            "en" to "Daily CSV exported successfully!",
            "zh" to "每日 CSV 导出成功！",
            "ko" to "일일 CSV 내보내기 완료!"
        ),
        "export_failed" to mapOf(
            "id" to "Gagal mengekspor CSV",
            "en" to "Failed to export CSV",
            "zh" to "导出 CSV 失败",
            "ko" to "CSV 내보내기 실패"
        ),
        "export_tooltip" to mapOf(
            "id" to "Ekspor agenda hari ini",
            "en" to "Export today's agenda",
            "zh" to "导出今日议程",
            "ko" to "오늘의 일정 내보내기"
        ),
        "export_no_tasks" to mapOf(
            "id" to "Tidak ada tugas untuk diekspor hari ini",
            "en" to "No tasks to export today",
            "zh" to "今天没有要导出的任务",
            "ko" to "오늘 내보낼 작업이 없습니다"
        ),
        "quick_add_placeholder" to mapOf(
            "id" to "Tambah tugas cepat harian...",
            "en" to "Add a quick daily task...",
            "zh" to "快速添加每日任务...",
            "ko" to "일일 작업을 빠르게 추가하세요..."
        ),
        "ai_assistant_card_title" to mapOf(
            "id" to "Asisten AI Tugas",
            "en" to "AI Task Assistant",
            "zh" to "AI 任务助手",
            "ko" to "AI 작업 도우미"
        ),
        "ai_assistant_card_desc" to mapOf(
            "id" to "Bicarakan tugas Anda, analisis dengan AI",
            "en" to "Dictate your tasks, analyze with AI",
            "zh" to "口述您的任务，使用 AI 进行分析",
            "ko" to "작업을 말하고 AI로 분석하세요"
        ),
        "tasks_header_prefix" to mapOf(
            "id" to "Agenda",
            "en" to "Agenda for",
            "zh" to "日程",
            "ko" to "일정"
        ),
        "tasks_unit" to mapOf(
            "id" to "Tugas",
            "en" to "Tasks",
            "zh" to "个任务",
            "ko" to "작업"
        ),
        "progress_completed_of" to mapOf(
            "id" to "Selesai %d dari %d tugas",
            "en" to "Completed %d of %d tasks",
            "zh" to "已完成 %d / %d 个任务",
            "ko" to "%d/%d개 작업 완료"
        ),
        "progress_no_tasks" to mapOf(
            "id" to "Tidak ada tugas hari ini",
            "en" to "No tasks for today",
            "zh" to "今天没有任务",
            "ko" to "오늘 일정이 없습니다"
        ),
        "dashboard_today_activity" to mapOf(
            "id" to "Aktivitas Hari Ini",
            "en" to "Today's Activity",
            "zh" to "今日活动",
            "ko" to "오늘의 활동"
        ),
        "completed_suffix" to mapOf(
            "id" to "Selesai",
            "en" to "Completed",
            "zh" to "已完成",
            "ko" to "완료됨"
        ),
        "prev_month" to mapOf(
            "id" to "Bulan Sebelumnya",
            "en" to "Previous Month",
            "zh" to "上个月",
            "ko" to "이전 달"
        ),
        "next_month" to mapOf(
            "id" to "Bulan Berikutnya",
            "en" to "Next Month",
            "zh" to "下个月",
            "ko" to "다음 달"
        ),
        "calendar_agenda" to mapOf(
            "id" to "Agenda Tanggal Ini",
            "en" to "Agenda for This Date",
            "zh" to "该日期的日程",
            "ko" to "해당 날짜의 일정"
        ),
        "calendar_no_tasks" to mapOf(
            "id" to "Tidak ada tugas untuk tanggal ini.",
            "en" to "No tasks for this date.",
            "zh" to "该日期没有任务。",
            "ko" to "해당 날짜에 작업이 없습니다."
        ),
        "filter_this_week" to mapOf(
            "id" to "Minggu ini",
            "en" to "This Week",
            "zh" to "本周",
            "ko" to "이번 주"
        ),
        "sort_by" to mapOf(
            "id" to "Urutkan",
            "en" to "Sort by",
            "zh" to "排序",
            "ko" to "정렬"
        ),
        "sort_manual" to mapOf(
            "id" to "Manual (Seret & Lepas)",
            "en" to "Manual (Drag & Drop)",
            "zh" to "手动排序 (拖放)",
            "ko" to "수동 정렬 (드래그)"
        ),
        "sort_creation_desc" to mapOf(
            "id" to "Terbaru",
            "en" to "Newest",
            "zh" to "最新创建",
            "ko" to "최신순"
        ),
        "sort_creation_asc" to mapOf(
            "id" to "Terlama",
            "en" to "Oldest",
            "zh" to "最早创建",
            "ko" to "오래된순"
        ),
        "sort_priority_desc" to mapOf(
            "id" to "Prioritas Tinggi",
            "en" to "High Priority",
            "zh" to "高优先级优先",
            "ko" to "높은 우선순위"
        ),
        "sort_priority_asc" to mapOf(
            "id" to "Prioritas Rendah",
            "en" to "Low Priority",
            "zh" to "低优先级优先",
            "ko" to "낮은 우선순위"
        ),
        "sort_alpha_asc" to mapOf(
            "id" to "A - Z",
            "en" to "A - Z",
            "zh" to "字母 A - Z",
            "ko" to "가나다순 A - Z"
        ),
        "sort_alpha_desc" to mapOf(
            "id" to "Z - A",
            "en" to "Z - A",
            "zh" to "字母 Z - A",
            "ko" to "역순 Z - A"
        ),
        "add_task_title" to mapOf(
            "id" to "Tambah Tugas Baru",
            "en" to "Add New Task",
            "zh" to "添加新任务",
            "ko" to "새 작업 추가"
        ),
        "edit_task_title" to mapOf(
            "id" to "Edit Tugas",
            "en" to "Edit Task",
            "zh" to "编辑任务",
            "ko" to "작업 수정"
        ),
        "task_title_label" to mapOf(
            "id" to "Judul Tugas",
            "en" to "Task Title",
            "zh" to "任务标题",
            "ko" to "작업 제목"
        ),
        "task_title_placeholder" to mapOf(
            "id" to "Contoh: Belajar Compose, Meeting dkk",
            "en" to "E.g., Learn Compose, Meeting etc.",
            "zh" to "例如：学习Compose，开会等",
            "ko" to "예: 컴포즈 공부하기, 회의 등"
        ),
        "task_desc_label" to mapOf(
            "id" to "Deskripsi Tugas (Opsional)",
            "en" to "Task Description (Optional)",
            "zh" to "任务描述（可选）",
            "ko" to "작업 설명 (선택 사항)"
        ),
        "task_desc_placeholder" to mapOf(
            "id" to "Tulis rincian atau catatan tugas di sini...",
            "en" to "Write task details or notes here...",
            "zh" to "在此处编写任务详细信息或备注...",
            "ko" to "여기에 작업 세부 정보나 메모를 작성하세요..."
        ),
        "category_label" to mapOf(
            "id" to "Kategori Tugas",
            "en" to "Task Category",
            "zh" to "任务类别",
            "ko" to "작업 카테고리"
        ),
        "custom_category_label" to mapOf(
            "id" to "Atau Buat Kategori/Tag Kustom",
            "en" to "Or Create Custom Category/Tag",
            "zh" to "或创建自定义类别/标签",
            "ko" to "또는 사용자 지정 카테고리/태그 만들기"
        ),
        "custom_category_placeholder" to mapOf(
            "id" to "Ketik nama kategori...",
            "en" to "Type category name...",
            "zh" to "输入类别名称...",
            "ko" to "카테고리 이름 입력..."
        ),
        "custom_category_btn" to mapOf(
            "id" to "Tambah",
            "en" to "Add",
            "zh" to "添加",
            "ko" to "추가"
        ),
        "priority_label" to mapOf(
            "id" to "Prioritas",
            "en" to "Priority",
            "zh" to "优先级",
            "ko" to "우선순위"
        ),
        "priority_high" to mapOf(
            "id" to "Tinggi",
            "en" to "High",
            "zh" to "高",
            "ko" to "높음"
        ),
        "priority_medium" to mapOf(
            "id" to "Sedang",
            "en" to "Medium",
            "zh" to "中",
            "ko" to "보통"
        ),
        "priority_low" to mapOf(
            "id" to "Rendah",
            "en" to "Low",
            "zh" to "低",
            "ko" to "낮음"
        ),
        "due_date_label" to mapOf(
            "id" to "Tenggat Tanggal",
            "en" to "Due Date",
            "zh" to "截止日期",
            "ko" to "마감 날짜"
        ),
        "due_time_label" to mapOf(
            "id" to "Tenggat Waktu",
            "en" to "Due Time",
            "zh" to "截止时间",
            "ko" to "마감 시간"
        ),
        "btn_save" to mapOf(
            "id" to "Simpan Tugas",
            "en" to "Save Task",
            "zh" to "保存任务",
            "ko" to "작업 저장"
        ),
        "btn_delete" to mapOf(
            "id" to "Hapus Tugas",
            "en" to "Delete Task",
            "zh" to "删除任务",
            "ko" to "작업 삭제"
        ),
        "btn_cancel" to mapOf(
            "id" to "Batal",
            "en" to "Cancel",
            "zh" to "取消",
            "ko" to "취소"
        ),
        "calendar_title" to mapOf(
            "id" to "Kalender Planner",
            "en" to "Calendar Planner",
            "zh" to "日历规划",
            "ko" to "캘린더 플래너"
        ),
        "stats_title" to mapOf(
            "id" to "Analisis Produktivitas",
            "en" to "Productivity Analytics",
            "zh" to "生产力分析",
            "ko" to "생산성 분석"
        ),
        "stats_weekly" to mapOf(
            "id" to "Penyelesaian Minggu Ini",
            "en" to "Weekly Completion",
            "zh" to "本周完成情况",
            "ko" to "이번 주 완료 현황"
        ),
        "stats_total" to mapOf(
            "id" to "Total Selesai",
            "en" to "Total Completed",
            "zh" to "总计已完成",
            "ko" to "총 완료 수"
        ),
        "stats_ontime" to mapOf(
            "id" to "Tepat Waktu",
            "en" to "On-Time",
            "zh" to "按时完成",
            "ko" to "제시간에 완료"
        ),
        "stats_rate" to mapOf(
            "id" to "Rasio Selesai",
            "en" to "Completion Rate",
            "zh" to "完成率",
            "ko" to "완료율"
        ),
        "stats_streak" to mapOf(
            "id" to "Streak Beruntun",
            "en" to "Current Streak",
            "zh" to "连续天数",
            "ko" to "연속 달성일"
        ),
        "profile_title" to mapOf(
            "id" to "Profil Pengguna",
            "en" to "User Profile",
            "zh" to "用户个人资料",
            "ko" to "사용자 프로필"
        ),
        "profile_edit_btn" to mapOf(
            "id" to "Edit Profil",
            "en" to "Edit Profile",
            "zh" to "编辑资料",
            "ko" to "프로필 수정"
        ),
        "profile_dark_mode" to mapOf(
            "id" to "Mode Gelap (Dark Mode)",
            "en" to "Dark Mode",
            "zh" to "深色模式",
            "ko" to "다크 모드"
        ),
        "profile_dark_mode_sub" to mapOf(
            "id" to "Gunakan tema gelap premium ala Apple",
            "en" to "Use Apple-inspired premium dark theme",
            "zh" to "使用苹果风格高端深色主题",
            "ko" to "애플 스타일 프리미엄 다크 테마 사용"
        ),
        "theme_selection_title" to mapOf(
            "id" to "Tampilan Tema",
            "en" to "Theme Appearance",
            "zh" to "Theme Appearance",
            "ko" to "테마 모양"
        ),
        "theme_light" to mapOf(
            "id" to "Terang",
            "en" to "Light",
            "zh" to "Light",
            "ko" to "라이트"
        ),
        "theme_dark" to mapOf(
            "id" to "Gelap",
            "en" to "Dark",
            "zh" to "Dark",
            "ko" to "다크"
        ),
        "accent_title" to mapOf(
            "id" to "Warna Aksen Premium",
            "en" to "Premium Accent Color",
            "zh" to "高端主题配色",
            "ko" to "프리미엄 강조 색상"
        ),
        "accent_sub" to mapOf(
            "id" to "Pilih warna aksen khas Apple yang cerah untuk menghias aplikasi",
            "en" to "Choose a vibrant, iconic Apple accent color to style the app",
            "zh" to "选择充满活力的经典苹果配色来美化应用",
            "ko" to "앱을 스타일링할 활기찬 애플 강조 색상을 선택하세요"
        ),
        "accent_blue" to mapOf(
            "id" to "Biru Apple",
            "en" to "Apple Blue",
            "zh" to "皇家蓝",
            "ko" to "애플 블루"
        ),
        "accent_purple" to mapOf(
            "id" to "Ungu Orchid",
            "en" to "Apple Purple",
            "zh" to "紫罗兰",
            "ko" to "애플 퍼플"
        ),
        "accent_teal" to mapOf(
            "id" to "Teal Cyan",
            "en" to "Apple Teal",
            "zh" to "极光绿",
            "ko" to "애플 틸"
        ),
        "accent_green" to mapOf(
            "id" to "Hijau Emerald",
            "en" to "Apple Green",
            "zh" to "翡翠绿",
            "ko" to "애플 그린"
        ),
        "accent_orange" to mapOf(
            "id" to "Oranye Sunset",
            "en" to "Apple Orange",
            "zh" to "夕阳橙",
            "ko" to "애플 오렌지"
        ),
        "accent_red" to mapOf(
            "id" to "Merah Crimson",
            "en" to "Apple Red",
            "zh" to "绯红赤",
            "ko" to "애플 레드"
        ),
        "accent_pink" to mapOf(
            "id" to "Pink Sakura",
            "en" to "Apple Pink",
            "zh" to "樱花粉",
            "ko" to "애플 핑크"
        ),
        "profile_daily_target" to mapOf(
            "id" to "Target Tugas Harian",
            "en" to "Daily Task Target",
            "zh" to "每日任务目标",
            "ko" to "일일 작업 목표"
        ),
        "profile_daily_target_sub" to mapOf(
            "id" to "Tentukan berapa tugas yang ingin diselesaikan tiap hari",
            "en" to "Set how many tasks you aim to complete each day",
            "zh" to "设置您每天计划完成的任务数",
            "ko" to "매일 완료하고자 하는 작업 수를 설정하세요"
        ),
        "profile_language" to mapOf(
            "id" to "Pilih Bahasa (Select Language)",
            "en" to "Select Language (Pilih Bahasa)",
            "zh" to "选择语言 (Language)",
            "ko" to "언어 선택 (Language)"
        ),
        "profile_language_sub" to mapOf(
            "id" to "Ganti bahasa antarmuka aplikasi",
            "en" to "Change the application interface language",
            "zh" to "更改应用程序界面语言",
            "ko" to "애플리케이션 인터페이스 언어 변경"
        ),
        "profile_achievements" to mapOf(
            "id" to "Lencana Pencapaian (Achievements)",
            "en" to "Achievement Badges",
            "zh" to "成就徽章 (Achievements)",
            "ko" to "업적 배지 (Achievements)"
        ),
        "profile_achieved" to mapOf(
            "id" to "Beres! 🎉",
            "en" to "Done! 🎉",
            "zh" to "完成! 🎉",
            "ko" to "완료! 🎉"
        ),
        "edit_profile_dialog_title" to mapOf(
            "id" to "Edit Profil",
            "en" to "Edit Profile",
            "zh" to "编辑资料",
            "ko" to "프로필 수정"
        ),
        "edit_profile_name" to mapOf(
            "id" to "Nama Lengkap",
            "en" to "Full Name",
            "zh" to "姓名",
            "ko" to "이름"
        ),
        "edit_profile_bio" to mapOf(
            "id" to "Motto / Bio",
            "en" to "Motto / Bio",
            "zh" to "签名 / 简介",
            "ko" to "모토 / 소개"
        ),
        "edit_profile_avatar_style" to mapOf(
            "id" to "Gaya Avatar",
            "en" to "Avatar Style",
            "zh" to "头像样式",
            "ko" to "아바타 스타일"
        ),
        "edit_profile_select_emoji" to mapOf(
            "id" to "Pilih Emoji",
            "en" to "Select Emoji",
            "zh" to "选择表情",
            "ko" to "이모지 선택"
        ),
        "edit_profile_custom_url" to mapOf(
            "id" to "Tautan Gambar (URL)",
            "en" to "Image Link (URL)",
            "zh" to "图片链接 (URL)",
            "ko" to "이미지 링크 (URL)"
        ),
        "dialog_btn_cancel" to mapOf(
            "id" to "Batal",
            "en" to "Cancel",
            "zh" to "取消",
            "ko" to "취소"
        ),
        "dialog_btn_save" to mapOf(
            "id" to "Simpan",
            "en" to "Save",
            "zh" to "保存",
            "ko" to "저장"
        ),
        "ai_assistant_title" to mapOf(
            "id" to "Asisten AI",
            "en" to "AI Assistant",
            "zh" to "AI 助手",
            "ko" to "AI 비서"
        ),
        "ai_high_thinking" to mapOf(
            "id" to "Berpikir Tingkat Tinggi",
            "en" to "High Thinking Mode",
            "zh" to "深度思考模式",
            "ko" to "고급 사고 모드"
        ),
        "ai_high_thinking_sub" to mapOf(
            "id" to "Gunakan model pro premium untuk analisis mendalam",
            "en" to "Use premium pro model for deep analysis",
            "zh" to "使用高级Pro模型进行深度分析",
            "ko" to "심층 분석을 위해 프리미엄 Pro 모델 사용"
        ),
        "ai_input_placeholder" to mapOf(
            "id" to "Ketik pesan di sini...",
            "en" to "Type a message here...",
            "zh" to "在此处输入消息...",
            "ko" to "여기에 메시지를 입력하세요..."
        ),
        "ai_btn_clear" to mapOf(
            "id" to "Hapus Chat",
            "en" to "Clear Chat",
            "zh" to "清空聊天",
            "ko" to "채팅 지우기"
        ),
        "ai_welcome_text" to mapOf(
            "id" to "Halo! Saya adalah Asisten AI Anda. 🎙️\n\nSaya bisa membantu Anda merencanakan hari, menyederhanakan tugas berat, menganalisis gambar berisi catatan, atau menuliskan tugas berdasarkan rekaman suara Anda.\n\nAda yang bisa saya bantu hari ini?",
            "en" to "Hello! I am your AI Assistant. 🎙️\n\nI can help you plan your day, simplify heavy tasks, analyze images with notes, or write down tasks based on your voice recordings.\n\nHow can I help you today?",
            "zh" to "你好！我是您的AI助手。 🎙️\n\n我可以帮助您规划一天、简化繁重任务、分析包含笔记的图像或根据您的录音写下任务。\n\n今天有什么我可以帮您的吗？",
            "ko" to "안녕하세요! 저는 당신의 AI 비서입니다. 🎙️\n\n하루 계획을 세우거나, 복잡한 작업을 단순화하고, 필기가 포함된 이미지를 분석하거나, 음성 녹음을 기반으로 작업을 작성하도록 도울 수 있습니다.\n\n오늘 어떤 도움이 필요하신가요?"
        ),
        "ai_clear_message" to mapOf(
            "id" to "Halo! Chat telah dibersihkan. Bagaimana saya bisa membantu Anda lagi?",
            "en" to "Hello! Chat has been cleared. How can I help you again?",
            "zh" to "你好！聊天已被清空。我还能如何帮您？",
            "ko" to "안녕하세요! 채팅이 초기화되었습니다. 다시 어떤 부분을 도와드릴까요?"
        ),
        "badge_pemula_title" to mapOf(
            "id" to "Pemula Produktif",
            "en" to "Productive Novice",
            "zh" to "富有成效的新手",
            "ko" to "생산적인 초보자"
        ),
        "badge_pemula_desc" to mapOf(
            "id" to "Selesaikan tugas pertamamu.",
            "en" to "Complete your first task.",
            "zh" to "完成你的第一个任务。",
            "ko" to "첫 번째 작업을 완료하세요."
        ),
        "badge_produktif_title" to mapOf(
            "id" to "Pejuang Rutinitas",
            "en" to "Routine Warrior",
            "zh" to "常规战士",
            "ko" to "루틴 전사"
        ),
        "badge_produktif_desc" to mapOf(
            "id" to "Selesaikan 5 tugas secara offline.",
            "en" to "Complete 5 tasks offline.",
            "zh" to "离线完成 5 个任务。",
            "ko" to "오프라인에서 5개의 작업을 완료하세요."
        ),
        "badge_master_title" to mapOf(
            "id" to "Master Harian",
            "en" to "Daily Master",
            "zh" to "每日大师",
            "ko" to "일일 마스터"
        ),
        "badge_master_desc" to mapOf(
            "id" to "Selesaikan 10 tugas keseluruhan.",
            "en" to "Complete 10 tasks in total.",
            "zh" to "总共完成 10 个任务。",
            "ko" to "총 10개의 작업을 완료하세요."
        ),
        "badge_konsisten_title" to mapOf(
            "id" to "Fokus Konsisten",
            "en" to "Consistent Focus",
            "zh" to "持续专注",
            "ko" to "일관된 집중"
        ),
        "badge_konsisten_desc" to mapOf(
            "id" to "Capai 3 hari beruntun penyelesaian tugas.",
            "en" to "Achieve a 3-day task completion streak.",
            "zh" to "连续 3 天完成任务。",
            "ko" to "3일 연속 작업 완료를 달성하세요."
        ),
        "badge_sempurna_title" to mapOf(
            "id" to "Hari Sempurna",
            "en" to "Perfect Day",
            "zh" to "完美的一天",
            "ko" to "완벽한 하루"
        ),
        "badge_sempurna_desc" to mapOf(
            "id" to "Selesaikan minimal 3 tugas hari ini tanpa tersisa.",
            "en" to "Complete at least 3 tasks today with none left.",
            "zh" to "今天完成至少 3 个任务，不留余地。",
            "ko" to "오늘 남김없이 최소 3개의 작업을 완료하세요."
        ),
        "task_form_edit_title" to mapOf(
            "id" to "Edit Tugas",
            "en" to "Edit Task",
            "zh" to "编辑任务",
            "ko" to "작업 수정"
        ),
        "task_form_add_title" to mapOf(
            "id" to "Tambah Tugas",
            "en" to "Add Task",
            "zh" to "添加任务",
            "ko" to "작업 추가"
        ),
        "task_form_title_label" to mapOf(
            "id" to "Judul Tugas",
            "en" to "Task Title",
            "zh" to "任务标题",
            "ko" to "작업 제목"
        ),
        "task_form_desc_label" to mapOf(
            "id" to "Deskripsi / Catatan",
            "en" to "Description / Notes",
            "zh" to "描述 / 备注",
            "ko" to "설명 / 메모"
        ),
        "task_form_date_label" to mapOf(
            "id" to "Tanggal",
            "en" to "Date",
            "zh" to "日期",
            "ko" to "날짜"
        ),
        "task_form_time_label" to mapOf(
            "id" to "Waktu",
            "en" to "Time",
            "zh" to "时间",
            "ko" to "시간"
        ),
        "task_form_banner" to mapOf(
            "id" to "Ketuk ikon mikrofon di sebelah kanan kolom untuk mendiktekan teks secara instan (seperti Notion).",
            "en" to "Tap the microphone icon on the right side of the field to dictate text instantly (like Notion).",
            "zh" to "点击输入框右侧的麦克风图标，即可像 Notion 一样即时听写文本。",
            "ko" to "필드 오른쪽에 있는 마이크 아이콘을 누르면 노션처럼 즉시 텍스트를 입력할 수 있습니다."
        ),
        "task_form_btn_save_changes" to mapOf(
            "id" to "Simpan Perubahan",
            "en" to "Save Changes",
            "zh" to "保存更改",
            "ko" to "변경사항 저장"
        ),
        "task_form_btn_save_new" to mapOf(
            "id" to "Simpan Tugas",
            "en" to "Save Task",
            "zh" to "保存任务",
            "ko" to "작업 저장"
        ),
        "task_form_mic_title" to mapOf(
            "id" to "Diktekan Judul",
            "en" to "Dictate Title",
            "zh" to "听写标题",
            "ko" to "제목 받아쓰기"
        ),
        "task_form_mic_desc" to mapOf(
            "id" to "Diktekan Deskripsi",
            "en" to "Dictate Description",
            "zh" to "听写描述",
            "ko" to "설명 받아쓰기"
        ),
        "category_college" to mapOf(
            "id" to "Kuliah",
            "en" to "College",
            "zh" to "大学",
            "ko" to "대학"
        ),
        "category_work" to mapOf(
            "id" to "Kerja",
            "en" to "Work",
            "zh" to "Work",
            "ko" to "업무"
        ),
        "category_gym" to mapOf(
            "id" to "Gym",
            "en" to "Gym",
            "zh" to "健身房",
            "ko" to "헬스장"
        ),
        "category_study" to mapOf(
            "id" to "Belajar",
            "en" to "Study",
            "zh" to "学习",
            "ko" to "공부"
        ),
        "category_worship" to mapOf(
            "id" to "Ibadah",
            "en" to "Worship",
            "zh" to "祈祷",
            "ko" to "예배"
        ),
        "category_personal" to mapOf(
            "id" to "Pribadi",
            "en" to "Personal",
            "zh" to "个人",
            "ko" to "개인"
        ),
        "category_shopping" to mapOf(
            "id" to "Belanja",
            "en" to "Shopping",
            "zh" to "购物",
            "ko" to "쇼핑"
        ),
        "category_health" to mapOf(
            "id" to "Kesehatan",
            "en" to "Health",
            "zh" to "健康",
            "ko" to "건강"
        ),
        "category_others" to mapOf(
            "id" to "Lainnya",
            "en" to "Others",
            "zh" to "其他",
            "ko" to "기타"
        ),
        "toast_voice_not_supported" to mapOf(
            "id" to "Fitur input suara tidak didukung di perangkat ini",
            "en" to "Voice input features are not supported on this device",
            "zh" to "此设备不支持语音输入功能",
            "ko" to "이 기기에서는 음성 입력 기능이 지원되지 않습니다."
        ),
        "prompt_dictate_title" to mapOf(
            "id" to "Diktekan judul tugas...",
            "en" to "Dictate task title...",
            "zh" to "听写任务标题...",
            "ko" to "작업 제목을 말하세요..."
        ),
        "prompt_dictate_desc" to mapOf(
            "id" to "Diktekan catatan tugas...",
            "en" to "Dictate task notes...",
            "zh" to "听写任务备注...",
            "ko" to "작업 메모를 말하세요..."
        ),
        "stats_screen_title" to mapOf(
            "id" to "Statistik Aktivitas",
            "en" to "Activity Statistics",
            "zh" to "活动统计",
            "ko" to "활동 통계"
        ),
        "stats_total_tasks" to mapOf(
            "id" to "Total Tugas",
            "en" to "Total Tasks",
            "zh" to "总任务",
            "ko" to "총 작업"
        ),
        "stats_completed" to mapOf(
            "id" to "Selesai",
            "en" to "Completed",
            "zh" to "已完成",
            "ko" to "완료"
        ),
        "stats_remaining" to mapOf(
            "id" to "Sisa Tugas",
            "en" to "Remaining",
            "zh" to "剩余",
            "ko" to "남음"
        ),
        "stats_completion_rate" to mapOf(
            "id" to "Rasio Penyelesaian",
            "en" to "Completion Rate",
            "zh" to "完成率",
            "ko" to "완료율"
        ),
        "stats_completion_rate_desc" to mapOf(
            "id" to "Tingkat keberhasilan Anda menyelesaikan agenda tugas secara tepat waktu.",
            "en" to "Your success rate in completing task agendas on time.",
            "zh" to "您按时完成任务议程的成功率。",
            "ko" to "작업 일정을 제시간에 완료하는 성공률입니다."
        ),
        "stats_weekly_chart_title" to mapOf(
            "id" to "Grafik Mingguan",
            "en" to "Weekly Chart",
            "zh" to "每周图表",
            "ko" to "주간 차트"
        ),
        "stats_weekly_chart_desc" to mapOf(
            "id" to "Jumlah tugas selesai dalam 7 hari terakhir",
            "en" to "Number of tasks completed in the last 7 days",
            "zh" to "最近7天内完成的任务数量",
            "ko" to "최근 7일 동안 완료된 작업 수"
        ),
        "stats_monthly_chart_title" to mapOf(
            "id" to "Grafik Bulanan",
            "en" to "Monthly Chart",
            "zh" to "每月图表",
            "ko" to "월간 차트"
        ),
        "stats_monthly_chart_desc" to mapOf(
            "id" to "Rangkuman tugas selesai per minggu",
            "en" to "Weekly completion summary",
            "zh" to "每周完成摘要",
            "ko" to "주간 완료 요약"
        ),
        "stats_week_label_prefix" to mapOf(
            "id" to "Mgg",
            "en" to "Wk",
            "zh" to "周",
            "ko" to "주"
        )
    )
}
