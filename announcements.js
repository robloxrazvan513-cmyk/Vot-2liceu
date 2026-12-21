/* Anunturi dinamice + clopotel notificari pentru Vot-2liceu */
(() => {
  const K = window.Concurs;
  if (!K || !K.sb) return;
  const sb = K.sb;
  const KEY = 'vot2liceu-announcements-seen';
  const safe = (s='') => String(s).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const validUrl = value => {
    try { const u = new URL(value); return ['https:','http:'].includes(u.protocol) ? u.href : ''; }
    catch { return ''; }
  };
  const videoEmbed = value => {
    const url = validUrl(value); if (!url) return '';
    const u = new URL(url);
    if (u.hostname === 'youtu.be') return 'https://www.youtube-nocookie.com/embed/' + encodeURIComponent(u.pathname.slice(1));
    if (u.hostname.endsWith('youtube.com')) {
      const id = u.searchParams.get('v') || u.pathname.split('/').filter(Boolean).pop();
      return id ? 'https://www.youtube-nocookie.com/embed/' + encodeURIComponent(id) : '';
    }
    if (u.hostname.endsWith('vimeo.com')) {
      const id = u.pathname.split('/').filter(Boolean).pop();
      return /^\d+$/.test(id || '') ? 'https://player.vimeo.com/video/' + id : '';
    }
    return '';
  };
  let rows = [];
  let seen = new Set(JSON.parse(localStorage.getItem(KEY) || '[]'));
  const root = document.getElementById('anunturi');
  if (!root) return;

  const bell = document.createElement('button');
  bell.type = 'button'; bell.className = 'vot-notify-bell';
  bell.setAttribute('aria-label','Notificări');
  bell.innerHTML = '🔔 <span class="vot-notify-count" hidden>0</span>';
  const header = document.querySelector('.top') || document.querySelector('header');
  if (header) header.appendChild(bell);

  const feed = document.createElement('div');
  feed.id = 'vot-announcements-feed';
  feed.setAttribute('aria-live','polite');
  root.appendChild(feed);

  const count = () => {
    const n = rows.filter(x => !seen.has(x.id)).length;
    const badge = bell.querySelector('.vot-notify-count');
    badge.textContent = n > 99 ? '99+' : String(n);
    badge.hidden = n === 0;
  };
  const render = () => {
    if (!rows.length) { feed.innerHTML = '<p class="vot-ann-empty">Nu există anunțuri noi momentan.</p>'; count(); return; }
    feed.innerHTML = rows.map(a => {
      const embed = videoEmbed(a.video_url);
      const video = embed ? '<div class="vot-media"><iframe src="'+safe(embed)+'" title="Video: '+safe(a.title)+'" loading="lazy" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowfullscreen></iframe></div>' :
        (validUrl(a.video_url) ? '<p><a rel="noopener noreferrer" target="_blank" href="'+safe(validUrl(a.video_url))+'">▶ Deschide videoclipul</a></p>' : '');
      const audio = validUrl(a.audio_url) ? '<audio controls preload="none" src="'+safe(validUrl(a.audio_url))+'">Browserul nu poate reda acest fișier audio.</audio>' : '';
      return '<article class="vot-ann-card"><time>'+new Date(a.created_at).toLocaleString('ro-RO')+'</time><h3>'+safe(a.title)+'</h3><p>'+safe(a.body).replace(/\n/g,'<br>')+'</p>'+video+audio+'</article>';
    }).join('');
    count();
  };
  async function load() {
    const {data,error} = await sb.from('announcements').select('id,title,body,video_url,audio_url,created_at').eq('is_published',true).order('created_at',{ascending:false}).limit(30);
    if (error) { console.warn('Anunturile nu au putut fi incarcate:',error.message); return; }
    rows = data || []; render();
  }
  bell.addEventListener('click', () => {
    seen = new Set(rows.map(x => x.id));
    localStorage.setItem(KEY, JSON.stringify([...seen]));
    count();
    root.scrollIntoView({behavior:'smooth',block:'start'});
  });
  load();
  sb.channel('vot-announcements-live')
    .on('postgres_changes',{event:'*',schema:'public',table:'announcements'},load)
    .subscribe();
})();