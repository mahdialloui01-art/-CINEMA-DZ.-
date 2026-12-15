"use client";

import { useMemo, useState } from "react";
import { Search, Play, Plus, Globe2, Clapperboard, Film, Tv, Sparkles, Bookmark, Menu } from "lucide-react";

type Title = { id:number; title:string; year:string; genre:string; kind:string; description:string; poster:string; featured?:boolean };
const titles:Title[] = [
 {id:1,title:"رحلة إلى المجهول",year:"2025",genre:"مغامرة",kind:"فيلم",description:"عنوان تجريبي لتوضيح شكل بطاقة العمل. ستُضاف الأعمال الفعلية بعد التحقق من حقوق عرضها.",poster:"https://images.unsplash.com/photo-1478720568477-152d9b164e26?w=900&q=85",featured:true},
 {id:2,title:"أضواء المدينة",year:"2024",genre:"دراما",kind:"فيلم",description:"نموذج تجريبي لبطاقة فيلم ضمن مكتبة CINEMA DZ.",poster:"https://images.unsplash.com/photo-1489599849927-2ee91azed5f?w=700&q=80"},
 {id:3,title:"الطريق الطويل",year:"2023",genre:"تشويق",kind:"مسلسل",description:"نموذج تجريبي لمسلسل ضمن المكتبة.",poster:"https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=700&q=80"},
 {id:4,title:"ما وراء النجوم",year:"2025",genre:"خيال علمي",kind:"فيلم",description:"نموذج تجريبي لعمل من الخيال العلمي.",poster:"https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?w=700&q=80"},
 {id:5,title:"ملفات غامضة",year:"2022",genre:"وثائقي",kind:"وثائقي",description:"نموذج تجريبي لعمل وثائقي.",poster:"https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=700&q=80"},
 {id:6,title:"المدينة الأخيرة",year:"2024",genre:"أكشن",kind:"مسلسل",description:"نموذج تجريبي لمسلسل تشويقي.",poster:"https://images.unsplash.com/photo-1519608487953-e999c86e7455?w=700&q=80"}
];
const categories=["الكل","أفلام","مسلسلات","وثائقيات"];
export default function Home(){
 const [query,setQuery]=useState(""); const [category,setCategory]=useState("الكل");
 const [language,setLanguage]=useState("العربية"); const [selected,setSelected]=useState<Title|null>(null);
 const [saved,setSaved]=useState<number[]>([]);
 const filtered=useMemo(()=>titles.filter(t=>(category==="الكل"||(category==="أفلام"&&t.kind==="فيلم")||(category==="مسلسلات"&&t.kind==="مسلسل")||(category==="وثائقيات"&&t.kind==="وثائقي"))&&(t.title.includes(query)||t.genre.includes(query))),[query,category]);
 const featured=titles[0];
 const toggle=(id:number)=>setSaved(s=>s.includes(id)?s.filter(x=>x!==id):[...s,id]);
 return <main>
  <header className="topbar">
   <a className="brand" href="#"><span className="brand-mark">C</span><span>CINEMA <b>DZ</b></span></a>
   <nav><a className="active" href="#">الرئيسية</a><a href="#catalog">الأفلام</a><a href="#catalog">المسلسلات</a><a href="#about">عن المنصة</a></nav>
   <div className="actions"><label className="search"><Search size={17}/><input value={query} onChange={e=>{setQuery(e.target.value);document.getElementById("catalog")?.scrollIntoView({behavior:"smooth"})}} placeholder="ابحث عن عنوان..."/></label>
   <select aria-label="Language" value={language} onChange={e=>setLanguage(e.target.value)}><option>العربية</option><option>Français</option><option>English</option></select><button className="menu" aria-label="القائمة"><Menu/></button></div>
  </header>
  <section className="hero" style={{backgroundImage:`linear-gradient(90deg,rgba(5,8,14,.10),#080b12 94%),linear-gradient(0deg,#080b12 0%,transparent 55%),url(${featured.poster})`}}>
   <div className="hero-content"><span className="eyebrow"><Sparkles size={15}/> اختيار CINEMA DZ</span><h1>{featured.title}</h1>
    <div className="meta"><span>{featured.year}</span><i/><span>{featured.genre}</span><i/><span>عنوان تجريبي</span></div>
    <p>{featured.description}</p><div className="hero-buttons"><button className="primary" onClick={()=>setSelected(featured)}><Play size={18} fill="currentColor"/> اكتشف العمل</button><button className="secondary" onClick={()=>toggle(featured.id)}><Plus size={18}/>{saved.includes(featured.id)?"أُضيف إلى قائمتي":"أضف إلى قائمتي"}</button></div>
   </div><div className="hero-side"><span>منصة اكتشاف سينمائي</span><strong>تبدأ من هنا</strong><small>أفلام • مسلسلات • وثائقيات</small></div>
  </section>
  <section className="trust-strip"><span><Film size={17}/> مكتبة متنوعة</span><span><Globe2 size={17}/> ثلاث لغات</span><span><Clapperboard size={17}/> تجربة سينمائية</span><span><Tv size={17}/> هاتف وكمبيوتر</span></section>
  <section id="catalog" className="catalog"><div className="section-heading"><div><span className="eyebrow">اكتشف عالمك</span><h2>تصفّح المكتبة</h2></div><span className="count">{filtered.length} أعمال تجريبية</span></div>
   <div className="filters">{categories.map(c=><button key={c} className={category===c?"chosen":""} onClick={()=>setCategory(c)}>{c}</button>)}</div>
   <div className="grid">{filtered.map(t=><article className="movie" key={t.id} onClick={()=>setSelected(t)}><div className="poster"><img src={t.poster} alt="" loading="lazy"/><span className="type">{t.kind}</span><button aria-label="أضف للمفضلة" className="save" onClick={e=>{e.stopPropagation();toggle(t.id)}}>{saved.includes(t.id)?"♥":"＋"}</button><div className="poster-play"><Play fill="currentColor"/></div></div><div className="movie-info"><h3>{t.title}</h3><p>{t.year}<span>•</span>{t.genre}</p></div></article>)}</div>
   {filtered.length===0&&<div className="empty">لا توجد نتائج مطابقة. جرّب كلمة أخرى.</div>}
  </section>
  <section className="join" id="about"><div><span className="eyebrow">CINEMA DZ</span><h2>قصتك القادمة تبدأ بفيلم.</h2><p>منصة لاكتشاف المحتوى السينمائي المرخّص والأعمال المجانية المسموح بعرضها.</p></div><a href="mailto:contact@cinemadz.example">تواصل معنا</a></section>
  <footer><a className="brand" href="#"><span className="brand-mark">C</span><span>CINEMA <b>DZ</b></span></a><p>© 2026 CINEMA DZ. جميع الحقوق محفوظة.</p><div><a href="#about">الخصوصية</a><a href="#about">شروط الاستخدام</a><a href="mailto:contact@cinemadz.example">اتصل بنا</a></div></footer>
  {selected&&<div className="modal-backdrop" onClick={()=>setSelected(null)}><div className="modal" onClick={e=>e.stopPropagation()}><button className="close" onClick={()=>setSelected(null)}>×</button><img src={selected.poster} alt=""/><div><span className="eyebrow">{selected.kind} · {selected.year}</span><h2>{selected.title}</h2><p>{selected.description}</p><p className="notice">المشاهدة غير مفعّلة في هذه النسخة. لن نضيف إلا روابط بث نملك حق عرضها أو أعمالاً موثقة من الملكية العامة.</p><button className="primary" onClick={()=>toggle(selected.id)}><Bookmark size={17}/> {saved.includes(selected.id)?"إزالة من قائمتي":"أضف إلى قائمتي"}</button></div></div></div>}
 </main>;
}