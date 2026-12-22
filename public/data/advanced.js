// Original contrast sets. Keep the order of languages and the IDs stable.
const codes=['en','ja','ko','zh','ar','de','fr','es','pt','it','nl','tr'];
const sets=[
['Jadwal & perubahan',[
'Penerbangan ditunda|The flight has been delayed|飛行機が遅れています|항공편이 지연됐어요|航班延误了|تأخرت الرحلة الجوية|Der Flug hat Verspätung|Le vol est retardé|El vuelo se ha retrasado|O voo atrasou|Il volo è in ritardo|De vlucht is vertraagd|Uçuş gecikti',
'Penerbangan dibatalkan|The flight has been canceled|飛行機が欠航になりました|항공편이 취소됐어요|航班取消了|أُلغيت الرحلة الجوية|Der Flug wurde gestrichen|Le vol est annulé|El vuelo se ha cancelado|O voo foi cancelado|Il volo è stato cancellato|De vlucht is geannuleerd|Uçuş iptal edildi',
'Penerbangan sudah berangkat|The flight has already departed|飛行機はもう出発しました|비행기가 이미 출발했어요|飞机已经起飞了|أقلعت الطائرة بالفعل|Das Flugzeug ist schon abgeflogen|L’avion est déjà parti|El avión ya ha salido|O avião já partiu|L’aereo è già partito|Het vliegtuig is al vertrokken|Uçak çoktan kalktı',
'Pesawat baru saja mendarat|The plane has just landed|飛行機は着陸したばかりです|비행기가 방금 착륙했어요|飞机刚刚降落|هبطت الطائرة للتو|Das Flugzeug ist gerade gelandet|L’avion vient d’atterrir|El avión acaba de aterrizar|O avião acabou de pousar|L’aereo è appena atterrato|Het vliegtuig is net geland|Uçak az önce indi',
'Rapat dimulai satu jam lagi|The meeting starts in an hour|会議は一時間後に始まります|회의는 한 시간 후에 시작해요|会议一小时后开始|يبدأ الاجتماع بعد ساعة|Die Besprechung beginnt in einer Stunde|La réunion commence dans une heure|La reunión empieza en una hora|A reunião começa daqui a uma hora|La riunione inizia tra un’ora|De vergadering begint over een uur|Toplantı bir saat sonra başlıyor',
'Rapat dimulai satu jam yang lalu|The meeting started an hour ago|会議は一時間前に始まりました|회의는 한 시간 전에 시작했어요|会议一小时前开始了|بدأ الاجتماع قبل ساعة|Die Besprechung begann vor einer Stunde|La réunion a commencé il y a une heure|La reunión empezó hace una hora|A reunião começou há uma hora|La riunione è iniziata un’ora fa|De vergadering begon een uur geleden|Toplantı bir saat önce başladı',
'Rapat berakhir satu jam lagi|The meeting ends in an hour|会議は一時間後に終わります|회의는 한 시간 후에 끝나요|会议一小时后结束|ينتهي الاجتماع بعد ساعة|Die Besprechung endet in einer Stunde|La réunion se termine dans une heure|La reunión termina en una hora|A reunião termina daqui a uma hora|La riunione finisce tra un’ora|De vergadering eindigt over een uur|Toplantı bir saat sonra bitiyor',
'Rapat berakhir satu jam yang lalu|The meeting ended an hour ago|会議は一時間前に終わりました|회의는 한 시간 전에 끝났어요|会议一小时前结束了|انتهى الاجتماع قبل ساعة|Die Besprechung endete vor einer Stunde|La réunion s’est terminée il y a une heure|La reunión terminó hace una hora|A reunião terminou há uma hora|La riunione è finita un’ora fa|De vergadering eindigde een uur geleden|Toplantı bir saat önce bitti'
]],
['Posisi & arah',[
'Di sebelah kiri stasiun|To the left of the station|駅の左側|역 왼쪽|车站左边|على يسار المحطة|Links vom Bahnhof|À gauche de la gare|A la izquierda de la estación|À esquerda da estação|A sinistra della stazione|Links van het station|İstasyonun solunda',
'Di sebelah kanan stasiun|To the right of the station|駅の右側|역 오른쪽|车站右边|على يمين المحطة|Rechts vom Bahnhof|À droite de la gare|A la derecha de la estación|À direita da estação|A destra della stazione|Rechts van het station|İstasyonun sağında',
'Di depan stasiun|In front of the station|駅の前|역 앞|车站前面|أمام المحطة|Vor dem Bahnhof|Devant la gare|Delante de la estación|Em frente à estação|Davanti alla stazione|Voor het station|İstasyonun önünde',
'Di belakang stasiun|Behind the station|駅の後ろ|역 뒤|车站后面|خلف المحطة|Hinter dem Bahnhof|Derrière la gare|Detrás de la estación|Atrás da estação|Dietro la stazione|Achter het station|İstasyonun arkasında',
'Di dalam stasiun|Inside the station|駅の中|역 안|车站里面|داخل المحطة|Im Bahnhof|Dans la gare|Dentro de la estación|Dentro da estação|Dentro la stazione|In het station|İstasyonun içinde',
'Di luar stasiun|Outside the station|駅の外|역 밖|车站外面|خارج المحطة|Außerhalb des Bahnhofs|À l’extérieur de la gare|Fuera de la estación|Fora da estação|Fuori dalla stazione|Buiten het station|İstasyonun dışında'
]],
['Kepastian & keputusan',[
'Saya sudah memutuskan|I have already decided|もう決めました|이미 결정했어요|我已经决定了|لقد قررت بالفعل|Ich habe mich schon entschieden|J’ai déjà décidé|Ya he decidido|Já decidi|Ho già deciso|Ik heb al besloten|Çoktan karar verdim',
'Saya belum memutuskan|I have not decided yet|まだ決めていません|아직 결정하지 않았어요|我还没决定|لم أقرر بعد|Ich habe mich noch nicht entschieden|Je n’ai pas encore décidé|Todavía no he decidido|Ainda não decidi|Non ho ancora deciso|Ik heb nog niet besloten|Henüz karar vermedim',
'Saya berubah pikiran|I changed my mind|考えが変わりました|마음이 바뀌었어요|我改变主意了|غيّرت رأيي|Ich habe meine Meinung geändert|J’ai changé d’avis|He cambiado de opinión|Mudei de ideia|Ho cambiato idea|Ik ben van gedachten veranderd|Fikrimi değiştirdim',
'Saya masih ragu|I still have doubts|まだ迷っています|아직도 망설이고 있어요|我仍有疑虑|ما زلت مترددا|Ich habe noch Zweifel|J’ai encore des doutes|Todavía tengo dudas|Ainda tenho dúvidas|Ho ancora dei dubbi|Ik twijfel nog|Hâlâ tereddüt ediyorum',
'Saya setuju sepenuhnya|I completely agree|全面的に賛成です|전적으로 동의해요|我完全同意|أوافق تماما|Ich stimme völlig zu|Je suis tout à fait d’accord|Estoy totalmente de acuerdo|Concordo plenamente|Sono pienamente d’accordo|Ik ben het er helemaal mee eens|Tamamen katılıyorum',
'Saya tidak setuju sama sekali|I completely disagree|全く賛成できません|전혀 동의하지 않아요|我完全不同意|لا أوافق إطلاقا|Ich stimme überhaupt nicht zu|Je ne suis pas du tout d’accord|No estoy para nada de acuerdo|Não concordo de jeito nenhum|Non sono affatto d’accordo|Ik ben het er helemaal niet mee eens|Hiç katılmıyorum'
]],
['Kosakata perjalanan',[
'Keberangkatan|departure|出発|출발|出发|المغادرة|die Abfahrt|le départ|la partida|a partida|la partenza|het vertrek|kalkış',
'Kedatangan|arrival|到着|도착|到达|الوصول|die Ankunft|l’arrivée|la llegada|a chegada|l’arrivo|de aankomst|varış',
'Pintu masuk|entrance|入口|입구|入口|المدخل|der Eingang|l’entrée|la entrada|a entrada|l’ingresso|de ingang|giriş',
'Pintu keluar|exit|出口|출구|出口|المخرج|der Ausgang|la sortie|la salida|a saída|l’uscita|de uitgang|çıkış',
'Peron|platform|ホーム|승강장|站台|رصيف القطار|der Bahnsteig|le quai|el andén|a plataforma|la banchina|het perron|peron',
'Bagasi|luggage|荷物|수하물|行李|الأمتعة|das Gepäck|les bagages|el equipaje|a bagagem|il bagaglio|de bagage|bagaj',
'Penumpang|passenger|乗客|승객|乘客|الراكب|der Fahrgast|le passager|el pasajero|o passageiro|il passeggero|de passagier|yolcu',
'Tiket sekali jalan|one-way ticket|片道切符|편도표|单程票|تذكرة ذهاب فقط|die einfache Fahrkarte|l’aller simple|el billete de ida|a passagem só de ida|il biglietto di sola andata|het enkele kaartje|tek yön bilet',
'Tiket pulang pergi|round-trip ticket|往復切符|왕복표|往返票|تذكرة ذهاب وعودة|die Hin- und Rückfahrkarte|l’aller-retour|el billete de ida y vuelta|a passagem de ida e volta|il biglietto di andata e ritorno|het retourtje|gidiş dönüş bileti',
'Pemesanan|reservation|予約|예약|预订|الحجز|die Reservierung|la réservation|la reserva|a reserva|la prenotazione|de reservering|rezervasyon'
]]];
export const advanced=Object.fromEntries(codes.map((code,i)=>[code,sets.flatMap(([category,rows],group)=>rows.map((row,n)=>{
 const parts=row.split('|');if(parts.length!==13)throw Error('Missing translation '+parts[0]);
 return {id:'plus-'+code+'-'+group+'-'+n,term:parts[i+1],meaning:parts[0],category,source:'original-word',cluster:group===0?('schedule-'+Math.floor(n/4)):group===1?'station':group===2?'decision':'travel'};
}))]));
export function regionalCards(rows){return Object.fromEntries(Object.entries(rows).map(([code,items])=>[code,items.map(([row,term,meaning,category])=>({id:'nxl-'+code+'-'+row,term,meaning,category,source:'nusax-lex',row}))]))}
