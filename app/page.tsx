"use client";

import { useMemo, useState } from "react";
import { Search, Play, Plus, Globe2, Clapperboard, Film, Tv, Sparkles, Bookmark, Menu } from "lucide-react";

type Lang = "العربية" | "Français" | "English";
type Title = { id:number; title:string; year:string; genre:string; kind:string; description:string; poster:string; featured?:boolean };
const titles:Title[] = [
 {id:1,title:"رحلة إلى المجهول",year:"2025",genre:"مغامرة",kind:"فيلم",description:"عنوان تجريبي لتوضيح شكل بطاقة العمل. ستُضاف الأعمال الفعلية بعد التحقق من حقوق عرضها.",poster:"https://images.unsplash.com/photo-1478720568477-152d9b164e26?w=900&q=85",featured:true},
 {id:2,title:"أضواء المدينة",year:"2024",genre:"دراما",kind:"فيلم",description:"نموذج تجريبي لبطاقة فيلم ضمن مكتبة CINEMA DZ.",poster:"https://images.unsplash.com/photo-1489599849927-2ee91azed5f?w=700&q=80"},
 {id:3,title:"الطريق الطويل",year:"2023",genre:"تشويق",kind:"مسلسل",description:"نموذج تجريبي لمسلسل ضمن المكتبة.",poster:"https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=700&q=80"},
 {id:4,title:"ما وراء النجوم",year:"2025",genre:"خيال علمي",kind:"فيلم",description:"نموذج تجريبي لعمل من الخيال العلمي.",poster:"https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?w=700&q=80"},
 {id:5,title:"ملفات غامضة",year:"2022",genre:"وثائقي",kind:"وثائقي",description:"نموذج تجريبي لعمل وثائقي.",poster:"https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=700&q=80"},
 {id:6,title:"المدينة الأخيرة",year:"2024",genre:"أكشن",kind:"مسلسل",description:"نموذج تجريبي لمسلسل تشويقي.",poster:"https://images.unsplash.com/photo-1519608487953-e999c86e7455?w=700&q=80"}
];
const words = {
 "العربية": {home:"الرئيسية",films:"الأفلام",series:"المسلسلات",about:"عن المنصة",search:"ابحث عن عنوان...",pick:"اختيار CINEMA DZ",tagline:"اكتشف عالماً من القصص السينمائية",year:"سنة الإنتاج",genre:"النوع",discover:"اكتشف العمل",add:"أضف إلى قائمتي",added:"أُضيف إلى قائمتي",library:"تصفّح المكتبة",discoverWorld:"اكتشف عالمك",all:"الكل",docs:"وثائقيات",empty:"لا توجد نتائج مطابقة. جرّب كلمة أخرى.",count:"أعمال تجريبية",collection:"مكتبة متنوعة",languages:"ثلاث لغات",experience:"تجربة سينمائية",devices:"هاتف وكمبيوتر",joinTitle:"قصتك القادمة تبدأ بفيلم.",joinText:"منصة لاكتشاف المحتوى السينمائي المرخّص والأعمال المجانية المسموح بعرضها.",contact:"تواصل معنا",rights:"جميع الحقوق محفوظة.",privacy:"الخصوصية",terms:"شروط الاستخدام",notice:"المشاهدة غير مفعّلة في هذه النسخة. لن نضيف إلا روابط بث نملك حق عرضها أو أعمالاً موثقة من الملكية العامة.",remove:"إزالة من قائمتي",demo:"عنوان تجريبي",platform:"منصة اكتشاف سينمائي",starts:"تبدأ من هنا",kinds:"أفلام • مسلسلات • وثائقيات",noStream:"المشاهدة غير متاحة حالياً"},
 "Français": {home:"Accueil",films:"Films",series:"Séries",about:"À propos",search:"Rechercher un titre...",pick:"Sélection CINEMA DZ",tagline:"Découvrez un monde d'histoires",year:"Année",genre:"Genre",discover:"Découvrir",add:"Ma liste",added:"Ajouté à ma liste",library:"Explorer le catalogue",discoverWorld:"À découvrir",all:"Tout",docs:"Documentaires",empty:"Aucun résultat. Essayez un autre terme.",count:"titres de démonstration",collection:"Catalogue varié",languages:"Trois langues",experience:"Expérience cinéma",devices:"Mobile et ordinateur",joinTitle:"Votre prochaine histoire commence ici.",joinText:"Une plateforme pour découvrir des œuvres sous licence et du contenu du domaine public.",contact:"Nous contacter",rights:"Tous droits réservés.",privacy:"Confidentialité",terms:"Conditions d'utilisation",notice:"La lecture vidéo n'est pas activée dans cette version. Seuls les contenus autorisés ou vérifiés du domaine public seront proposés.",remove:"Retirer de ma liste",demo:"Démo",platform:"Plateforme de découverte",starts:"Tout commence ici",kinds:"Films • Séries • Documentaires",noStream:"Lecture indisponible pour le moment"},
 "English": {home:"Home",films:"Films",series:"Series",about:"About",search:"Search titles...",pick:"CINEMA DZ PICK",tagline:"Discover a world of cinematic stories",year:"Year",genre:"Genre",discover:"Explore title",add:"Add to my list",added:"Added to my list",library:"Browse the catalogue",discoverWorld:"Discover",all:"All",docs:"Documentaries",empty:"No matching titles. Try another search.",count:"demo titles",collection:"A varied catalogue",languages:"Three languages",experience:"A cinematic experience",devices:"Mobile and desktop",joinTitle:"Your next story starts with a film.",joinText:"Discover licensed cinema and works verified as public domain.",contact:"Contact",rights:"All rights reserved.",privacy:"Privacy",terms:"Terms of use",notice:"Playback is not enabled in this version. Only licensed titles or verified public-domain works will be added.",remove:"Remove from my list",demo:"Demo title",platform:"A cinema discovery platform",starts:"It starts here",kinds:"Films • Series • Documentaries",noStream:"Playback is not available yet"}
} as const;
const categories = (lang:Lang) => lang==="العربية"?["الكل","أفلام","مسلسلات","وثائقيات"]:lang==="Français"?["Tout","Films","Séries","Documentaires"]:["All","Films","Series","Documentaries"];

export default function Home(){
 const [query,setQuery]=useState(""); const [category,setCategory]=useState("الكل");
 const [language,setLanguage]=useState<Lang>("العربية"); const [selected,setSelected]=useState<Title|null>(null);
 const [saved,setSaved]=useState<number[]>([]);
 const t=words[language]; const cats=categories(language);
 const featured=titles[0];
 const filtered=useMemo(()=>titles.filter(x=>{
   const kindMatch=category===cats[0]||(category===cats[1]&&x.kind==="فيلم")||(category===cats[2]&&x.kind==="مسلسل")||(category===cats[3]&&x.kind==="وثائقي");
   return kindMatch&&(x.title.toLowerCase().includes(query.toLowerCase())||x.genre.toLowerCase().includes(query.toLowerCase()));
 }),[query,category,cats]);
 const toggle=(id:number)=>setSaved(s=>s.includes(id)?s.filter(x=>x!==id):[...s,id]);
 const categoryChange=(next:string)=>setCategory(next);
 return <main dir={language==="العربية"?"rtl":"ltr"}>
  <header className="topbar">
   <a className="brand" href="/"><span className="brand-mark">C</span><span>CINEMA <b>DZ</b></span></a>
   <nav><a className="active" href="/">{t.home}</a><a href="#catalog">{t.films}</a><a href="#catalog">{t.series}</a><a href="#about">{t.about}</a></nav>
   <div className="actions"><label className="search"><Search size={17}/><input value={query} onChange={e=>{setQuery(e.target.value);document.getElementById("catalog")?.scrollIntoView({behavior:"smooth"})}} placeholder={t.search}/></label>
   <select aria-label="Language" value={language} onChange={e=>{const v=e.target.value as Lang;setLanguage(v);setCategory(categories(v)[0])}}><option>العربية</option><option>Français</option><option>English</option></select><button className="menu" aria-label="Menu"><Menu/></button></div>
  </header>
  <section className="hero" style={{backgroundImage:`linear-gradient(90deg,rgba(5,8,14,.10),#080b12 94%),linear-gradient(0deg,#080b12 0%,transparent 55%),url(${featured.poster})`}}>
   <div className="hero-content"><span className="eyebrow"><Sparkles size={15}/> {t.pick}</span><h1>{t.tagline}</h1>
    <div className="meta"><span>{featured.year}</span><i/><span>{featured.genre}</span><i/><span>{t.demo}</span></div>
    <p>{featured.description}</p><div className="hero-buttons"><button className="primary" onClick={()=>setSelected(featured)}><Play size={18} fill="currentColor"/> {t.discover}</button><button className="secondary" onClick={()=>toggle(featured.id)}><Plus size={18}/>{saved.includes(featured.id)?t.added:t.add}</button></div>
   </div><div className="hero-side"><span>{t.platform}</span><strong>{t.starts}</strong><small>{t.kinds}</small></div>
  </section>
  <section className="trust-strip"><span><Film size={17}/> {t.collection}</span><span><Globe2 size={17}/> {t.languages}</span><span><Clapperboard size={17}/> {t.experience}</span><span><Tv size={17}/> {t.devices}</span></section>
  <section id="catalog" className="catalog"><div className="section-heading"><div><span className="eyebrow">{t.discoverWorld}</span><h2>{t.library}</h2></div><span className="count">{filtered.length} {t.count}</span></div>
   <div className="filters">{cats.map(c=><button key={c} className={category===c?"chosen":""} onClick={()=>categoryChange(c)}>{c}</button>)}</div>
   <div className="grid">{filtered.map(x=><article className="movie" key={x.id} onClick={()=>setSelected(x)}><div className="poster"><img src={x.poster} alt="" loading="lazy"/><span className="type">{language==="العربية"?x.kind:language==="Français"?(x.kind==="فيلم"?"Film":x.kind==="مسلسل"?"Série":"Documentaire"):(x.kind==="فيلم"?"Film":x.kind==="مسلسل"?"Series":"Documentary")}</span><button aria-label="Save" className="save" onClick={e=>{e.stopPropagation();toggle(x.id)}}>{saved.includes(x.id)?"♥":"＋"}</button><div className="poster-play"><Play fill="currentColor"/></div></div><div className="movie-info"><h3>{x.title}</h3><p>{x.year}<span>•</span>{x.genre}</p></div></article>)}</div>
   {filtered.length===0&&<div className="empty">{t.empty}</div>}
  </section>
  <section className="join" id="about"><div><span className="eyebrow">CINEMA DZ</span><h2>{t.joinTitle}</h2><p>{t.joinText}</p></div><a href="/contact">{t.contact}</a></section>
  <footer><a className="brand" href="/"><span className="brand-mark">C</span><span>CINEMA <b>DZ</b></span></a><p>© 2026 CINEMA DZ. {t.rights}</p><div><a href="/privacy">{t.privacy}</a><a href="/terms">{t.terms}</a><a href="/contact">{t.contact}</a></div></footer>
  {selected&&<div className="modal-backdrop" onClick={()=>setSelected(null)}><div className="modal" onClick={e=>e.stopPropagation()}><button className="close" onClick={()=>setSelected(null)}>×</button><img src={selected.poster} alt=""/><div><span className="eyebrow">{selected.kind} · {selected.year}</span><h2>{selected.title}</h2><p>{selected.description}</p><p className="notice">{t.notice}</p><button className="primary" onClick={()=>toggle(selected.id)}><Bookmark size={17}/> {saved.includes(selected.id)?t.remove:t.add}</button></div></div></div>}
 </main>;
}