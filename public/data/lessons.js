import {newPhrases} from './world-words.js';
// Original starter phrases, not a copied corpus. Indonesian meanings shared by every course.
// Script/transliteration included where appropriate. Language variants noted in catalog.
export const topics=[
 {name:"Sapaan & sopan santun",icon:"☀",description:"Mulai percakapan pertama."},
 {name:"Perkenalan",icon:"✦",description:"Ceritakan sedikit tentang dirimu."},
 {name:"Kebutuhan sehari-hari",icon:"⌂",description:"Ungkapan praktis di mana saja."},
 {name:"Angka & waktu",icon:"◷",description:"Hitung dan atur waktumu."}
];
const meanings=[
 ["Halo","Selamat pagi","Selamat malam","Terima kasih","Tolong","Maaf","Sampai jumpa","Ya"],
 ["Tidak","Apa kabar?","Saya baik-baik saja","Siapa nama Anda?","Nama saya Darfin","Senang bertemu dengan Anda","Saya dari Indonesia","Saya sedang belajar"],
 ["Berapa harganya?","Di mana toilet?","Saya ingin air","Saya lapar","Saya tidak mengerti","Bisa ulangi?","Tolong bantu saya","Sampai besok"],
 ["Satu","Dua","Tiga","Empat","Lima","Hari ini","Besok","Sekarang"]
];
const packs={
 ...newPhrases,
 en:["Hello","Good morning","Good evening","Thank you","Please","Sorry","See you","Yes","No","How are you?","I'm fine","What's your name?","My name is Darfin","Nice to meet you","I'm from Indonesia","I'm learning","How much is it?","Where is the restroom?","I'd like some water","I'm hungry","I don't understand","Could you repeat that?","Please help me","See you tomorrow","One","Two","Three","Four","Five","Today","Tomorrow","Now"],
 ja:["こんにちは|Konnichiwa","おはようございます|Ohayō gozaimasu","こんばんは|Konbanwa","ありがとうございます|Arigatō gozaimasu","お願いします|Onegaishimasu","すみません|Sumimasen","また会いましょう|Mata aimashō","はい|Hai","いいえ|Iie","お元気ですか？|Ogenki desu ka?","元気です|Genki desu","お名前は何ですか？|Onamae wa nan desu ka?","ダルフィンです|Darufin desu","はじめまして|Hajimemashite","インドネシア出身です|Indoneshia shusshin desu","勉強しています|Benkyō shiteimasu","いくらですか？|Ikura desu ka?","トイレはどこですか？|Toire wa doko desu ka?","水をください|Mizu o kudasai","お腹がすきました|Onaka ga sukimashita","わかりません|Wakarimasen","もう一度お願いします|Mō ichido onegaishimasu","助けてください|Tasukete kudasai","また明日|Mata ashita","一|Ichi","二|Ni","三|San","四|Yon","五|Go","今日|Kyō","明日|Ashita","今|Ima"],
 ko:["안녕하세요|Annyeonghaseyo","좋은 아침이에요|Joeun achimieyo","좋은 저녁이에요|Joeun jeonyeogieyo","감사합니다|Gamsahamnida","부탁합니다|Butakhamnida","죄송합니다|Joesonghamnida","또 만나요|Tto mannayo","네|Ne","아니요|Aniyo","잘 지내세요?|Jal jinaeseyo?","잘 지내요|Jal jinaeyo","이름이 뭐예요?|Ireumi mwoyeyo?","제 이름은 다르핀입니다|Je ireumeun Dareupinimnida","만나서 반갑습니다|Mannaseo bangapseumnida","인도네시아에서 왔어요|Indonesiaeseo wasseoyo","공부하고 있어요|Gongbuhago isseoyo","얼마예요?|Eolmayeyo?","화장실이 어디예요?|Hwajangsiri eodiyeyo?","물 주세요|Mul juseyo","배고파요|Baegopayo","이해 못 하겠어요|Ihae mot hagesseoyo","다시 말해 주세요|Dasi malhae juseyo","도와주세요|Dowajuseyo","내일 봐요|Naeil bwayo","하나|Hana","둘|Dul","셋|Set","넷|Net","다섯|Daseot","오늘|Oneul","내일|Naeil","지금|Jigeum"],
 zh:["你好|Nǐ hǎo","早上好|Zǎoshang hǎo","晚上好|Wǎnshang hǎo","谢谢|Xièxie","请|Qǐng","对不起|Duìbuqǐ","再见|Zàijiàn","是的|Shì de","不是|Bú shì","你好吗？|Nǐ hǎo ma?","我很好|Wǒ hěn hǎo","你叫什么名字？|Nǐ jiào shénme míngzi?","我叫达尔芬|Wǒ jiào Dá'ěrfēn","很高兴认识你|Hěn gāoxìng rènshi nǐ","我来自印度尼西亚|Wǒ láizì Yìndùníxīyà","我正在学习|Wǒ zhèngzài xuéxí","多少钱？|Duōshao qián?","洗手间在哪里？|Xǐshǒujiān zài nǎlǐ?","我想喝水|Wǒ xiǎng hē shuǐ","我饿了|Wǒ è le","我不明白|Wǒ bù míngbai","请再说一遍|Qǐng zài shuō yí biàn","请帮帮我|Qǐng bāngbang wǒ","明天见|Míngtiān jiàn","一|Yī","二|Èr","三|Sān","四|Sì","五|Wǔ","今天|Jīntiān","明天|Míngtiān","现在|Xiànzài"],
 ar:["مرحبًا|Marḥaban","صباح الخير|Ṣabāḥ al-khayr","مساء الخير|Masāʾ al-khayr","شكرًا|Shukran","من فضلك|Min faḍlik","آسف|Āsif","إلى اللقاء|Ilā al-liqāʾ","نعم|Naʿam","لا|Lā","كيف حالك؟|Kayfa ḥāluk?","أنا بخير|Anā bikhayr","ما اسمك؟|Mā ismuk?","اسمي دارفين|Ismī Dārfīn","تشرفت بلقائك|Tasharraftu biliqāʾik","أنا من إندونيسيا|Anā min Indūnīsiyā","أنا أتعلم|Anā ataʿallam","كم السعر؟|Kam as-siʿr?","أين الحمام؟|Ayna al-ḥammām?","أريد ماءً|Urīdu māʾan","أنا جائع|Anā jāʾiʿ","لا أفهم|Lā afham","هل يمكنك أن تكرر؟|Hal yumkinuka an tukarrir?","ساعدني من فضلك|Sāʿidnī min faḍlik","أراك غدًا|Arāka ghadan","واحد|Wāḥid","اثنان|Ithnān","ثلاثة|Thalātha","أربعة|Arbaʿa","خمسة|Khamsa","اليوم|Al-yawm","غدًا|Ghadan","الآن|Al-ān"],
 de:["Hallo","Guten Morgen","Guten Abend","Danke","Bitte","Entschuldigung","Bis bald","Ja","Nein","Wie geht es Ihnen?","Mir geht es gut","Wie heißen Sie?","Ich heiße Darfin","Freut mich, Sie kennenzulernen","Ich komme aus Indonesien","Ich lerne gerade","Wie viel kostet das?","Wo ist die Toilette?","Ich möchte Wasser","Ich habe Hunger","Ich verstehe nicht","Können Sie das wiederholen?","Bitte helfen Sie mir","Bis morgen","Eins","Zwei","Drei","Vier","Fünf","Heute","Morgen","Jetzt"],
 fr:["Salut","Bonjour","Bonsoir","Merci","S’il vous plaît","Désolé","À bientôt","Oui","Non","Comment allez-vous ?","Je vais bien","Comment vous appelez-vous ?","Je m'appelle Darfin","Enchanté","Je viens d'Indonésie","J'apprends","Combien ça coûte ?","Où sont les toilettes ?","Je voudrais de l'eau","J'ai faim","Je ne comprends pas","Pouvez-vous répéter ?","Aidez-moi, s'il vous plaît","À demain","Un","Deux","Trois","Quatre","Cinq","Aujourd'hui","Demain","Maintenant"],
 es:["Hola","Buenos días","Buenas noches","Gracias","Por favor","Lo siento","Hasta luego","Sí","No","¿Cómo está?","Estoy bien","¿Cómo se llama?","Me llamo Darfin","Mucho gusto","Soy de Indonesia","Estoy aprendiendo","¿Cuánto cuesta?","¿Dónde está el baño?","Quiero agua","Tengo hambre","No entiendo","¿Puede repetir?","Ayúdeme, por favor","Hasta mañana","Uno","Dos","Tres","Cuatro","Cinco","Hoy","Mañana","Ahora"]
};
const regional={
 jv:[["Sugeng enjing","Selamat pagi"],["Matur nuwun","Terima kasih"],["Nyuwun pangapunten","Mohon maaf"],["Inggih","Ya"],["Mboten","Tidak"],["Piye kabare?","Apa kabar? (ngoko)"],["Aku saka Indonesia","Saya dari Indonesia (ngoko)"],["Pira regane?","Berapa harganya? (ngoko)"],["Siji","Satu"],["Loro","Dua"],["Telu","Tiga"],["Papat","Empat"],["Lima","Lima"],["Dina iki","Hari ini"],["Sesuk","Besok"],["Saiki","Sekarang"]],
 su:[["Wilujeng enjing","Selamat pagi"],["Wilujeng wengi","Selamat malam"],["Hatur nuhun","Terima kasih"],["Punten","Permisi"],["Muhun","Ya"],["Henteu","Tidak"],["Kumaha damang?","Apa kabar?"],["Abdi ti Indonesia","Saya dari Indonesia"],["Sabaraha hargana?","Berapa harganya?"],["Hiji","Satu"],["Dua","Dua"],["Tilu","Tiga"],["Opat","Empat"],["Lima","Lima"],["Dinten ieu","Hari ini"],["Isukan","Besok"]]
};
export const languages=[
 ["en","Inggris","English","en-US","EN","#d9eaff","Dunia","Ungkapan internasional sehari-hari"],
 ["ja","Jepang","日本語","ja-JP","あ","#ffe0e5","Dunia","Kana dan ungkapan sopan"],
 ["ko","Korea","한국어","ko-KR","한","#dfddff","Dunia","Hangul dan percakapan sopan"],
 ["zh","Mandarin","简体中文","zh-CN","汉","#ffe7d1","Dunia","Aksara sederhana dan pinyin"],
 ["ar","Arab","العربية","ar","ع","#d9f0df","Dunia","Bahasa Arab baku; beberapa bentuk jamak/gender bervariasi"],
 ["de","Jerman","Deutsch","de-DE","DE","#e9e2ff","Dunia","Percakapan formal pemula"],
 ["fr","Prancis","Français","fr-FR","FR","#d9edf1","Dunia","Ungkapan sopan sehari-hari"],
 ["es","Spanyol","Español","es-ES","ES","#ffeace","Dunia","Ungkapan pemula"],
 ["pt","Portugis","Português","pt-BR","PT","#dcf0dd","Dunia","Ungkapan pemula, kosakata, dan variasi Brasil"],
 ["it","Italia","Italiano","it-IT","IT","#f8e2d0","Dunia","Percakapan dasar dan kosakata sehari-hari"],
 ["nl","Belanda","Nederlands","nl-NL","NL","#e2eafb","Dunia","Ungkapan dasar dan kosakata sehari-hari"],
 ["tr","Turki","Türkçe","tr-TR","TR","#f8ddd8","Dunia","Ungkapan sopan dan kosakata sehari-hari"],
 ["jv","Jawa","Basa Jawa","jv","ꦗ","#f1e3c8","Nusantara","Ragam ngoko dan krama diberi konteks; latihan korpus"],
 ["su","Sunda","Basa Sunda","su","ᮞ","#d4efdd","Nusantara","Ungkapan dasar dan latihan korpus"],
 ["bug","Bugis","Basa Ugi","bug","ᨅ","#f6dcc9","Nusantara","Latihan kalimat paralel NusaX"],
 ["ban","Bali","Basa Bali","ban","ᬩ","#ffdfeb","Nusantara","Latihan kalimat paralel NusaX"],
 ["ace","Aceh","Bahsa Acèh","ace","AC","#e0e7f6","Nusantara","Latihan kalimat paralel NusaX"],
 ["min","Minangkabau","Baso Minang","min","MI","#f5e2b3","Nusantara","Latihan kalimat paralel NusaX"],
 ["bbc","Batak Toba","Hata Batak","bbc","BT","#e8dff4","Nusantara","Latihan kalimat paralel NusaX"],
 ["bjn","Banjar","Basa Banjar","bjn","BJ","#d9efe8","Nusantara","Latihan kalimat paralel NusaX"],
 ["mad","Madura","Bâsa Madhurâ","mad","MD","#f5e1cc","Nusantara","Latihan kalimat paralel NusaX"],
 ["nij","Dayak Ngaju","Basa Ngaju","nij","NG","#dde8d9","Nusantara","Latihan kalimat paralel NusaX"],
 ["wakatobi","Wakatobi","Tukang Besi",null,"WA","#cdeee5","Nusantara","Popalia (Binongko) serta kelompok utara dan selatan · kosakata riset dengan atribusi"],
 ["wolio","Wolio","Bahasa Wolio",null,"WO","#f1dfbd","Nusantara","Kosakata riset Wolio · Buton"],
 ["cia","Cia-Cia","Bahasa Cia-Cia",null,"CI","#eadcf1","Nusantara","Varietas Wasambua · Buton"],
 ["muna","Muna","Bahasa Muna",null,"MU","#dce8d1","Nusantara","Varietas Katobu–Tongkuno"],
 ["mak","Makassar","Basa Mangkasara’",null,"MA","#f5dfca","Nusantara","Kosakata riset Makassar · Sulawesi Selatan"],
 ["tolaki","Tolaki","Bahasa Tolaki",null,"TO","#dbe7f6","Nusantara","Kosakata riset Tolaki · Sulawesi Tenggara"],
 ["kulisusu","Kulisusu","Bahasa Kulisusu",null,"KU","#e0eacb","Nusantara","Kosakata riset Kulisusu · Buton Utara"],
 ["moronene","Moronene","Bahasa Moronene",null,"MO","#f4dfd9","Nusantara","Kosakata riset Moronene · Sulawesi Tenggara"],
 ["lasalimu","Lasalimu","Bahasa Lasalimu",null,"LA","#dfebf0","Nusantara","Kosakata riset Lasalimu · Buton"]
].map(([id,name,native,locale,glyph,color,group,description])=>({id,name,native,locale,glyph,color,group,description}));
export const starter=Object.fromEntries(languages.map(l=>[l.id,packs[l.id]?packs[l.id].map((s,i)=>{let [term,roman]=s.split("|");return {id:l.id+"-starter-"+i,term,roman,meaning:meanings.flat()[i],topic:Math.floor(i/8),source:"original"}}): (regional[l.id]||[]).map(([term,meaning],i)=>({id:l.id+"-starter-"+i,term,meaning,topic:Math.floor(i/8),source:"original"}))]));
export const grammar={
 en:["Urutan dasar: subjek + kata kerja + objek. I drink water = Saya minum air.","Untuk bertanya, gunakan kata tanya seperti where, what, how; misalnya Where is the restroom?"],
 ja:["Partikel は (wa) menandai topik. Kata kerja umumnya berada di akhir kalimat.","Gunakan bentuk sopan です (desu) dan ます (masu) saat berbicara dengan orang yang baru dikenal."],
 ko:["Kata kerja umumnya berada di akhir kalimat. Akhiran -요 memberi nuansa sopan.","Angka 하나 sampai 다섯 adalah angka asli Korea; ada sistem angka Sino-Korea untuk konteks lain."],
 zh:["Urutan dasar umumnya subjek + verba + objek. Nada Pinyin memengaruhi makna.","Mandarin tidak memiliki satu bentuk ya/tidak yang cocok untuk semua pertanyaan. Sering kali jawab dengan kata kerja pertanyaannya."],
 ar:["Bahasa Arab ditulis dari kanan ke kiri. Materi ini memakai bahasa Arab baku, bukan dialek percakapan.","Bentuk kata dan sapaan dapat berbeda menurut gender dan jumlah orang. Contoh memakai bentuk maskulin tunggal jika relevan."],
 de:["Kata kerja pada pernyataan sederhana biasanya menempati posisi kedua: Ich lerne Deutsch.","Nomina ditulis dengan huruf kapital; artikel der, die, das perlu dipelajari bersama nomina."],
 fr:["Subjek umumnya mendahului kata kerja. Je = saya; vous = Anda / kalian.","Gunakan vous untuk situasi formal; tu lebih akrab. Bonjour juga menjadi sapaan pagi."],
 es:["Urutan sederhana subjek + verba + objek; subjek sering dihilangkan jika sudah jelas.","Buenos días digunakan pada pagi hari. Buenas noches bisa menjadi sapaan malam atau ucapan sebelum berpisah."],
 pt:["Dalam bahasa Portugis, kata benda biasanya bergender. Obrigado dipakai penutur laki-laki, obrigada penutur perempuan."],
 it:["Nomina memiliki gender dan jumlah; hafalkan artikel bersama nomina. La casa = rumah."],
 nl:["Kata kerja pada kalimat utama sederhana sering berada di posisi kedua. Ik lees een boek = saya membaca buku."],
 tr:["Bahasa Turki menambahkan akhiran pada kata. Urutan umum subjek–objek–kata kerja; Türkçe öğreniyorum = saya belajar bahasa Turki."],
 jv:["Bahasa Jawa memiliki tingkat tutur, antara lain ngoko untuk akrab dan krama untuk konteks sopan. Jangan mencampur ragam tanpa memperhatikan lawan bicara."],
 su:["Ragam bahasa Sunda berubah menurut situasi dan hubungan penutur. Materi awal menggunakan sapaan sopan secara umum."]
};
