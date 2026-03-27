// ============================================
// NấuĂn - Single Page Application
// ============================================

const API = '';
let currentUser = null;
let currentPage = 'home';
let categories = [];

// ============ API Helper ============
async function api(path, options = {}) {
    const res = await fetch(API + path, {
        headers: { 'Content-Type': 'application/json', ...options.headers },
        ...options
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(data.error || 'Có lỗi xảy ra');
    return data;
}

// ============ Toast ============
function toast(message, type = 'success') {
    const container = document.getElementById('toastContainer');
    const el = document.createElement('div');
    el.className = `toast toast-${type}`;
    el.textContent = message;
    container.appendChild(el);
    setTimeout(() => el.remove(), 3000);
}

// ============ Init ============
async function init() {
    try {
        currentUser = await api('/api/auth/me');
        categories = await api('/api/recipes/categories');
        renderApp();
    } catch {
        renderAuth();
    }
}

// ============ Auth Pages ============
function renderAuth(mode = 'login') {
    const app = document.getElementById('app');
    app.innerHTML = `
        <div class="auth-container">
            <div class="auth-card">
                <div class="auth-logo">
                    <h1>🍳 NấuĂn</h1>
                    <p>${mode === 'login' ? 'Đăng nhập để khám phá công thức ngon' : 'Tạo tài khoản mới'}</p>
                </div>
                <div id="authForm">
                    ${mode === 'login' ? `
                        <div class="form-group">
                            <label>📧 Email</label>
                            <input class="form-input" id="loginEmail" type="email" placeholder="email@example.com">
                        </div>
                        <div class="form-group">
                            <label>🔒 Mật khẩu</label>
                            <input class="form-input" id="loginPassword" type="password" placeholder="Nhập mật khẩu">
                        </div>
                        <button class="btn btn-primary btn-block btn-lg" onclick="handleLogin()">Đăng nhập</button>
                        <div style="text-align:center;margin-top:16px">
                            <a href="#" onclick="event.preventDefault();showForgotPassword()" style="color:var(--primary);font-size:0.9rem">Quên mật khẩu?</a>
                        </div>
                        <div style="text-align:center;margin-top:20px;color:var(--text-secondary)">
                            Chưa có tài khoản? <a href="#" onclick="event.preventDefault();renderAuth('register')" style="color:var(--primary);font-weight:600">Đăng ký</a>
                        </div>
                    ` : `
                        <div class="form-group">
                            <label>👤 Tên hiển thị</label>
                            <input class="form-input" id="regName" placeholder="Tên của bạn">
                        </div>
                        <div class="form-group">
                            <label>📧 Email</label>
                            <input class="form-input" id="regEmail" type="email" placeholder="email@example.com">
                        </div>
                        <div class="form-group">
                            <label>🔒 Mật khẩu</label>
                            <input class="form-input" id="regPassword" type="password" placeholder="Tối thiểu 6 ký tự">
                        </div>
                        <button class="btn btn-primary btn-block btn-lg" onclick="handleRegister()">Đăng ký</button>
                        <div style="text-align:center;margin-top:20px;color:var(--text-secondary)">
                            Đã có tài khoản? <a href="#" onclick="event.preventDefault();renderAuth('login')" style="color:var(--primary);font-weight:600">Đăng nhập</a>
                        </div>
                    `}
                </div>
            </div>
        </div>`;
}

async function handleLogin() {
    try {
        currentUser = await api('/api/auth/login', {
            method: 'POST',
            body: JSON.stringify({ email: document.getElementById('loginEmail').value, password: document.getElementById('loginPassword').value })
        });
        categories = await api('/api/recipes/categories');
        toast('Đăng nhập thành công! 🎉');
        renderApp();
    } catch (e) { toast(e.message, 'error'); }
}

async function handleRegister() {
    try {
        currentUser = await api('/api/auth/register', {
            method: 'POST',
            body: JSON.stringify({
                displayName: document.getElementById('regName').value,
                email: document.getElementById('regEmail').value,
                password: document.getElementById('regPassword').value
            })
        });
        categories = await api('/api/recipes/categories');
        toast('Đăng ký thành công! 🎉');
        renderApp();
    } catch (e) { toast(e.message, 'error'); }
}

function showForgotPassword() {
    const email = prompt('Nhập email để reset mật khẩu:');
    if (email) {
        api('/api/auth/reset-password', { method: 'POST', body: JSON.stringify({ email }) })
            .then(() => toast('Mật khẩu đã reset thành: 123456'))
            .catch(e => toast(e.message, 'error'));
    }
}

// ============ Main App Layout ============
function renderApp() {
    const app = document.getElementById('app');
    const isAdmin = currentUser.role === 'ADMIN' || currentUser.role === 'MANAGER';
    app.innerHTML = `
        <div class="app-layout">
            <aside class="sidebar">
                <div class="sidebar-brand">
                    <span style="font-size:1.8rem">🍳</span>
                    <h2>NấuĂn</h2>
                </div>
                <nav class="sidebar-nav">
                    <div class="nav-item ${currentPage==='home'?'active':''}" onclick="navigate('home')">
                        <span class="icon">🏠</span> Trang chủ
                    </div>
                    <div class="nav-item ${currentPage==='my-recipes'?'active':''}" onclick="navigate('my-recipes')">
                        <span class="icon">📖</span> Công thức của tôi
                    </div>
                    <div class="nav-item ${currentPage==='favorites'?'active':''}" onclick="navigate('favorites')">
                        <span class="icon">❤️</span> Yêu thích
                    </div>
                    <div class="nav-item ${currentPage==='history'?'active':''}" onclick="navigate('history')">
                        <span class="icon">🕐</span> Lịch sử
                    </div>
                    <div class="nav-item ${currentPage==='suggestions'?'active':''}" onclick="navigate('suggestions')">
                        <span class="icon">💡</span> Gợi ý
                    </div>
                    <div class="nav-divider"></div>
                    <div class="nav-item ${currentPage==='create'?'active':''}" onclick="navigate('create')">
                        <span class="icon">➕</span> Thêm công thức
                    </div>
                    ${isAdmin ? `
                    <div class="nav-divider"></div>
                    <div class="nav-item ${currentPage==='admin'?'active':''}" onclick="navigate('admin')">
                        <span class="icon">⚙️</span> Quản trị
                    </div>` : ''}
                    <div class="nav-divider"></div>
                    <div class="nav-item ${currentPage==='profile'?'active':''}" onclick="navigate('profile')">
                        <span class="icon">👤</span> Hồ sơ
                    </div>
                    <div class="nav-item ${currentPage==='settings'?'active':''}" onclick="navigate('settings')">
                        <span class="icon">🎨</span> Cài đặt
                    </div>
                </nav>
                <div class="sidebar-footer">
                    <div class="user-info">
                        <div class="avatar">${currentUser.displayName.charAt(0).toUpperCase()}</div>
                        <div>
                            <div class="name">${currentUser.displayName}</div>
                            <div class="role">${currentUser.role}</div>
                        </div>
                    </div>
                    <button class="btn btn-secondary btn-sm btn-block" onclick="handleLogout()">🚪 Đăng xuất</button>
                </div>
            </aside>
            <main class="main-content">
                <div id="topBar"></div>
                <div class="page-content" id="pageContent">
                    <div class="loading"><div class="spinner"></div></div>
                </div>
            </main>
        </div>`;
    loadPage(currentPage);
}

async function handleLogout() {
    await api('/api/auth/logout', { method: 'POST' }).catch(() => {});
    currentUser = null;
    toast('Đã đăng xuất');
    renderAuth();
}

function navigate(page) {
    currentPage = page;
    renderApp();
}

// ============ Page Router ============
async function loadPage(page) {
    const content = document.getElementById('pageContent');
    const topBar = document.getElementById('topBar');

    switch (page) {
        case 'home': await renderHome(content, topBar); break;
        case 'my-recipes': await renderMyRecipes(content, topBar); break;
        case 'favorites': await renderFavorites(content, topBar); break;
        case 'history': await renderHistory(content, topBar); break;
        case 'suggestions': await renderSuggestions(content, topBar); break;
        case 'create': renderRecipeForm(content, topBar); break;
        case 'admin': await renderAdmin(content, topBar); break;
        case 'profile': renderProfile(content, topBar); break;
        case 'settings': renderSettings(content, topBar); break;
    }
}

// ============ Home Page ============
async function renderHome(content, topBar) {
    topBar.innerHTML = `
        <div class="top-bar">
            <div class="search-box">
                <input id="searchInput" placeholder="Tìm công thức..." onkeyup="if(event.key==='Enter')searchRecipes()">
            </div>
            <div class="filter-pills">
                <button class="pill active" onclick="filterByCategory(null, this)">Tất cả</button>
                ${categories.map(c => `<button class="pill" onclick="filterByCategory(${c.id}, this)">${c.name}</button>`).join('')}
            </div>
        </div>`;

    try {
        const recipes = await api('/api/recipes');
        content.innerHTML = recipes.length ? `
            <h2 class="page-title">🍲 Khám phá Công thức</h2>
            <div class="recipe-grid">${recipes.map(r => recipeCard(r)).join('')}</div>
        ` : '<div class="empty-state"><div class="emoji">🍽️</div><h3>Chưa có công thức nào</h3><p>Hãy thêm công thức đầu tiên!</p></div>';
    } catch (e) { content.innerHTML = `<div class="empty-state"><div class="emoji">❌</div><h3>${e.message}</h3></div>`; }
}

async function searchRecipes() {
    const keyword = document.getElementById('searchInput').value;
    const content = document.getElementById('pageContent');
    try {
        const recipes = await api(`/api/recipes?keyword=${encodeURIComponent(keyword)}`);
        content.innerHTML = `
            <h2 class="page-title">🔍 Kết quả: "${keyword}"</h2>
            <div class="recipe-grid">${recipes.map(r => recipeCard(r)).join('')}</div>
        `;
        if (!recipes.length) content.innerHTML = '<div class="empty-state"><div class="emoji">🔍</div><h3>Không tìm thấy kết quả</h3></div>';
    } catch (e) { toast(e.message, 'error'); }
}

async function filterByCategory(catId, el) {
    document.querySelectorAll('.pill').forEach(p => p.classList.remove('active'));
    el.classList.add('active');
    const content = document.getElementById('pageContent');
    try {
        const url = catId ? `/api/recipes?categoryId=${catId}` : '/api/recipes';
        const recipes = await api(url);
        const catName = catId ? categories.find(c => c.id === catId)?.name : 'Tất cả';
        content.innerHTML = recipes.length ?
            `<h2 class="page-title">🍲 ${catName}</h2><div class="recipe-grid">${recipes.map(r => recipeCard(r)).join('')}</div>` :
            '<div class="empty-state"><div class="emoji">🍽️</div><h3>Không có công thức</h3></div>';
    } catch (e) { toast(e.message, 'error'); }
}

// ============ Recipe Card ============
function recipeCard(r) {
    const stars = renderStars(r.avgRating);
    const imgStyle = r.imagePath ? `background-image:url('${r.imagePath}')` : `background:linear-gradient(135deg, #ffecd2, #fcb69f)`;
    return `
        <div class="recipe-card" onclick="showRecipeDetail(${r.id})">
            <div class="card-image" style="${imgStyle}">
                <span class="card-badge">${r.categoryName || 'Chung'}</span>
            </div>
            <div class="card-body">
                <h3>${r.title}</h3>
                <div class="card-meta">
                    <span>⏱ ${r.cookTimeMinutes} phút</span>
                    <span>📊 ${r.difficulty === 'EASY' ? 'Dễ' : r.difficulty === 'HARD' ? 'Khó' : 'Trung bình'}</span>
                </div>
                <div class="card-rating">
                    ${stars}
                    <span style="color:var(--text-muted);font-size:0.82rem;margin-left:4px">(${r.ratingCount})</span>
                </div>
                <div class="card-author">
                    <span class="mini-avatar">${(r.authorName || 'U').charAt(0)}</span>
                    <span style="color:var(--text-secondary)">${r.authorName || 'Ẩn danh'}</span>
                </div>
            </div>
        </div>`;
}

function renderStars(avg) {
    let s = '';
    for (let i = 1; i <= 5; i++) s += `<span class="stars${i <= Math.round(avg) ? '' : '-empty'}">★</span>`;
    return s;
}

// ============ Recipe Detail ============
async function showRecipeDetail(id) {
    const content = document.getElementById('pageContent');
    const topBar = document.getElementById('topBar');
    topBar.innerHTML = `<div class="top-bar"><button class="btn btn-secondary btn-sm" onclick="navigate('home')">← Quay lại</button></div>`;
    content.innerHTML = '<div class="loading"><div class="spinner"></div></div>';

    try {
        const recipe = await api(`/api/recipes/${id}`);
        const comments = await api(`/api/recipes/${id}/comments`);
        const favRes = await api(`/api/recipes/${id}/is-favorite`);
        const myRating = await api(`/api/recipes/${id}/my-rating`);

        const isFav = favRes.isFavorite;
        const isOwner = recipe.userId === currentUser.id;
        const imgSrc = recipe.imagePath || 'https://images.unsplash.com/photo-1495521821757-a1efb6729352?w=800';

        content.innerHTML = `
            <div class="recipe-detail">
                <div class="detail-hero">
                    <img src="${imgSrc}" alt="${recipe.title}" onerror="this.src='https://images.unsplash.com/photo-1495521821757-a1efb6729352?w=800'">
                    <div class="detail-hero-overlay">
                        <h1>${recipe.title}</h1>
                        <div class="card-meta" style="color:rgba(255,255,255,0.8)">
                            <span>👨‍🍳 ${recipe.authorName}</span>
                            <span>⏱ ${recipe.cookTimeMinutes} phút</span>
                            <span>📊 ${recipe.difficulty === 'EASY' ? 'Dễ' : recipe.difficulty === 'HARD' ? 'Khó' : 'TB'}</span>
                            <span>📂 ${recipe.categoryName || 'Chung'}</span>
                        </div>
                    </div>
                </div>

                <div class="detail-actions">
                    <button class="btn ${isFav ? 'btn-danger' : 'btn-secondary'}" onclick="toggleFav(${id})" id="favBtn">
                        ${isFav ? '❤️ Đã thích' : '🤍 Yêu thích'}
                    </button>
                    ${isOwner ? `
                        <button class="btn btn-secondary" onclick="editRecipe(${id})">✏️ Sửa</button>
                        <button class="btn btn-danger" onclick="deleteRecipe(${id})">🗑 Xóa</button>
                    ` : ''}
                </div>

                ${recipe.description ? `
                <div class="detail-section">
                    <h2>📝 Mô tả</h2>
                    <p style="color:var(--text-secondary)">${recipe.description}</p>
                </div>` : ''}

                <div class="detail-section">
                    <h2>🥕 Nguyên liệu (${recipe.ingredients.length})</h2>
                    <ul class="ingredient-list">
                        ${recipe.ingredients.map(i => `
                            <li>
                                <div class="ingredient-check" onclick="this.classList.toggle('checked');this.innerHTML=this.classList.contains('checked')?'✓':''"></div>
                                <span><strong>${i.name}</strong> ${i.quantity ? `— ${i.quantity} ${i.unit}` : ''}</span>
                            </li>
                        `).join('')}
                    </ul>
                </div>

                <div class="detail-section">
                    <h2>👨‍🍳 Các bước thực hiện</h2>
                    <div class="step-list">
                        ${recipe.steps.map(s => `
                            <div class="step-item">
                                <div class="step-number">${s.stepNumber}</div>
                                <div class="step-text">${s.description}</div>
                            </div>
                        `).join('')}
                    </div>
                </div>

                <div class="detail-section">
                    <h2>⭐ Đánh giá (${renderStars(recipe.avgRating)} ${recipe.avgRating.toFixed(1)})</h2>
                    <p style="color:var(--text-secondary);margin-bottom:8px">Đánh giá của bạn:</p>
                    <div class="rating-input">
                        ${[1,2,3,4,5].map(s => `<span class="rating-star ${s <= myRating.stars ? 'active' : ''}" onclick="rateRecipe(${id}, ${s})" data-star="${s}">★</span>`).join('')}
                    </div>
                </div>

                <div class="detail-section">
                    <h2>💬 Bình luận (${comments.length})</h2>
                    <div class="comment-form">
                        <input id="commentInput" placeholder="Viết bình luận...">
                        <button class="btn btn-primary btn-sm" onclick="addComment(${id})">Gửi</button>
                    </div>
                    <div id="commentList">
                        ${comments.map(c => commentHtml(c)).join('')}
                    </div>
                </div>
            </div>`;
    } catch (e) { content.innerHTML = `<div class="empty-state"><div class="emoji">❌</div><h3>${e.message}</h3></div>`; }
}

function commentHtml(c) {
    const isOwner = c.userId === currentUser.id;
    return `
        <div class="comment-item">
            <div class="avatar" style="width:36px;height:36px;font-size:0.8rem">${(c.userName || 'U').charAt(0)}</div>
            <div class="comment-body">
                <div class="name">${c.userName || 'Ẩn danh'} <span class="date">${c.createdAt ? new Date(c.createdAt).toLocaleDateString('vi') : ''}</span></div>
                <div class="text">${c.content}</div>
            </div>
            ${isOwner ? `<button class="btn-icon" onclick="deleteComment(${c.id}, ${c.recipeId})">🗑</button>` : ''}
        </div>`;
}

async function toggleFav(id) {
    try {
        const res = await api(`/api/recipes/${id}/favorite`, { method: 'POST' });
        const btn = document.getElementById('favBtn');
        btn.className = `btn ${res.isFavorite ? 'btn-danger' : 'btn-secondary'}`;
        btn.innerHTML = res.isFavorite ? '❤️ Đã thích' : '🤍 Yêu thích';
        toast(res.isFavorite ? 'Đã thêm yêu thích ❤️' : 'Đã bỏ yêu thích');
    } catch (e) { toast(e.message, 'error'); }
}

async function rateRecipe(id, stars) {
    try {
        await api(`/api/recipes/${id}/rate`, { method: 'POST', body: JSON.stringify({ stars }) });
        document.querySelectorAll('.rating-star').forEach(el => {
            el.classList.toggle('active', parseInt(el.dataset.star) <= stars);
        });
        toast(`Đã đánh giá ${stars} sao ⭐`);
    } catch (e) { toast(e.message, 'error'); }
}

async function addComment(recipeId) {
    const input = document.getElementById('commentInput');
    if (!input.value.trim()) return;
    try {
        const c = await api(`/api/recipes/${recipeId}/comments`, {
            method: 'POST', body: JSON.stringify({ content: input.value })
        });
        document.getElementById('commentList').insertAdjacentHTML('afterbegin', commentHtml(c));
        input.value = '';
        toast('Đã gửi bình luận 💬');
    } catch (e) { toast(e.message, 'error'); }
}

async function deleteComment(commentId, recipeId) {
    if (!confirm('Xóa bình luận này?')) return;
    try {
        await api(`/api/recipes/comments/${commentId}`, { method: 'DELETE' });
        showRecipeDetail(recipeId);
        toast('Đã xóa bình luận');
    } catch (e) { toast(e.message, 'error'); }
}

async function deleteRecipe(id) {
    if (!confirm('Bạn có chắc muốn xóa công thức này?')) return;
    try {
        await api(`/api/recipes/${id}`, { method: 'DELETE' });
        toast('Đã xóa công thức');
        navigate('home');
    } catch (e) { toast(e.message, 'error'); }
}

// ============ My Recipes, Favorites, History, Suggestions ============
async function renderMyRecipes(content, topBar) {
    topBar.innerHTML = '<div class="top-bar"><b>📖 Công thức của tôi</b></div>';
    try {
        const recipes = await api('/api/recipes/my');
        content.innerHTML = recipes.length ?
            `<h2 class="page-title">📖 Công thức của tôi</h2><div class="recipe-grid">${recipes.map(r=>recipeCard(r)).join('')}</div>` :
            '<div class="empty-state"><div class="emoji">📝</div><h3>Bạn chưa có công thức nào</h3><button class="btn btn-primary" onclick="navigate(\'create\')">➕ Tạo ngay</button></div>';
    } catch (e) { toast(e.message, 'error'); }
}

async function renderFavorites(content, topBar) {
    topBar.innerHTML = '<div class="top-bar"><b>❤️ Yêu thích</b></div>';
    try {
        const recipes = await api('/api/recipes/favorites');
        content.innerHTML = recipes.length ?
            `<h2 class="page-title">❤️ Yêu thích</h2><div class="recipe-grid">${recipes.map(r=>recipeCard(r)).join('')}</div>` :
            '<div class="empty-state"><div class="emoji">💔</div><h3>Chưa có công thức yêu thích</h3></div>';
    } catch (e) { toast(e.message, 'error'); }
}

async function renderHistory(content, topBar) {
    topBar.innerHTML = '<div class="top-bar"><b>🕐 Lịch sử xem</b></div>';
    try {
        const recipes = await api('/api/recipes/history');
        content.innerHTML = recipes.length ?
            `<h2 class="page-title">🕐 Lịch sử xem</h2><div class="recipe-grid">${recipes.map(r=>recipeCard(r)).join('')}</div>` :
            '<div class="empty-state"><div class="emoji">📚</div><h3>Chưa xem công thức nào</h3></div>';
    } catch (e) { toast(e.message, 'error'); }
}

async function renderSuggestions(content, topBar) {
    topBar.innerHTML = '<div class="top-bar"><b>💡 Gợi ý cho bạn</b></div>';
    try {
        const recipes = await api('/api/recipes/suggestions');
        content.innerHTML = recipes.length ?
            `<h2 class="page-title">💡 Gợi ý cho bạn</h2><div class="recipe-grid">${recipes.map(r=>recipeCard(r)).join('')}</div>` :
            '<div class="empty-state"><div class="emoji">🤔</div><h3>Chưa có gợi ý</h3></div>';
    } catch (e) { toast(e.message, 'error'); }
}

// ============ Recipe Form ============
let editingRecipe = null;
let selectedImageFile = null;

async function editRecipe(id) {
    editingRecipe = await api(`/api/recipes/${id}`);
    currentPage = 'create';
    renderApp();
}

function renderRecipeForm(content, topBar) {
    const r = editingRecipe;
    topBar.innerHTML = `<div class="top-bar"><button class="btn btn-secondary btn-sm" onclick="editingRecipe=null;navigate('home')">← Quay lại</button><b style="margin-left:16px">${r ? '✏️ Sửa công thức' : '➕ Thêm công thức mới'}</b></div>`;

    content.innerHTML = `
        <div class="form-page">
            <div class="detail-section">
                <div class="form-group">
                    <label>Tên công thức *</label>
                    <input class="form-input" id="fTitle" value="${r?.title || ''}" placeholder="VD: Phở Bò Hà Nội">
                </div>
                <div class="form-group">
                    <label>Mô tả</label>
                    <textarea class="form-input" id="fDesc" rows="3" placeholder="Mô tả ngắn về món ăn...">${r?.description || ''}</textarea>
                </div>
                <div style="display:grid;grid-template-columns:1fr 1fr 1fr;gap:12px">
                    <div class="form-group">
                        <label>Loại món</label>
                        <select class="form-input" id="fCategory">
                            <option value="">Chọn loại</option>
                            ${categories.map(c => `<option value="${c.id}" ${r?.categoryId===c.id?'selected':''}>${c.name}</option>`).join('')}
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Độ khó</label>
                        <select class="form-input" id="fDifficulty">
                            <option value="EASY" ${r?.difficulty==='EASY'?'selected':''}>Dễ</option>
                            <option value="MEDIUM" ${!r||r.difficulty==='MEDIUM'?'selected':''}>Trung bình</option>
                            <option value="HARD" ${r?.difficulty==='HARD'?'selected':''}>Khó</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Thời gian (phút)</label>
                        <input class="form-input" id="fCookTime" type="number" value="${r?.cookTimeMinutes || 30}">
                    </div>
                </div>
                <div class="form-group">
                    <label>📷 Hình ảnh</label>
                    <div id="imageUploadArea" class="image-upload-area" onclick="document.getElementById('fImageFile').click()">
                        <input type="file" id="fImageFile" accept="image/*" style="display:none" onchange="handleImageSelect(event)">
                        <div id="imagePreviewContainer">
                            ${r?.imagePath ? `<img id="imagePreview" src="${r.imagePath}" style="max-width:100%;max-height:200px;border-radius:8px">` : `
                            <div style="text-align:center;padding:30px 20px;color:var(--text-secondary)">
                                <div style="font-size:2.5rem;margin-bottom:8px">📷</div>
                                <p style="margin:0;font-weight:600">Nhấp để chọn ảnh</p>
                                <p style="margin:4px 0 0;font-size:0.85rem;color:var(--text-muted)">Hỗ trợ JPG, PNG, GIF (tối đa 10MB)</p>
                            </div>`}
                        </div>
                    </div>
                    <input type="hidden" id="fImage" value="${r?.imagePath || ''}">
                </div>
            </div>

            <div class="detail-section">
                <h2>🥕 Nguyên liệu</h2>
                <div id="ingredientRows">
                    ${(r?.ingredients || [{ name: '', quantity: '', unit: '' }]).map((i, idx) => ingredientRow(i, idx)).join('')}
                </div>
                <button class="btn btn-secondary btn-sm" onclick="addIngredientRow()" style="margin-top:8px">+ Thêm nguyên liệu</button>
            </div>

            <div class="detail-section">
                <h2>📝 Các bước</h2>
                <div id="stepRows">
                    ${(r?.steps || [{ description: '' }]).map((s, idx) => stepRow(s, idx)).join('')}
                </div>
                <button class="btn btn-secondary btn-sm" onclick="addStepRow()" style="margin-top:8px">+ Thêm bước</button>
            </div>

            <button class="btn btn-primary btn-lg btn-block" id="saveRecipeBtn" onclick="saveRecipe()">${r ? '💾 Cập nhật' : '💾 Lưu công thức'}</button>
        </div>`;
    selectedImageFile = null;
}

function ingredientRow(i = {}, idx) {
    return `<div class="dynamic-row"><input class="form-input ing-name" placeholder="Tên NL" value="${i.name || ''}"><input class="form-input ing-qty" placeholder="SL" value="${i.quantity || ''}" style="max-width:80px"><input class="form-input ing-unit" placeholder="ĐV" value="${i.unit || ''}" style="max-width:80px"><button class="remove-btn" onclick="this.parentElement.remove()">✕</button></div>`;
}

function stepRow(s = {}, idx) {
    return `<div class="dynamic-row"><span style="font-weight:700;color:var(--primary);min-width:50px">Bước ${idx + 1}</span><input class="form-input step-desc" placeholder="Mô tả bước..." value="${s.description || ''}"><button class="remove-btn" onclick="this.parentElement.remove()">✕</button></div>`;
}

function addIngredientRow() {
    document.getElementById('ingredientRows').insertAdjacentHTML('beforeend', ingredientRow({}, 0));
}

function addStepRow() {
    const rows = document.getElementById('stepRows');
    const count = rows.querySelectorAll('.dynamic-row').length;
    rows.insertAdjacentHTML('beforeend', stepRow({}, count));
}

function handleImageSelect(event) {
    const file = event.target.files[0];
    if (!file) return;

    if (!file.type.startsWith('image/')) {
        toast('Chỉ chấp nhận file hình ảnh!', 'error');
        return;
    }
    if (file.size > 10 * 1024 * 1024) {
        toast('File quá lớn! Tối đa 10MB', 'error');
        return;
    }

    selectedImageFile = file;
    const reader = new FileReader();
    reader.onload = function(e) {
        document.getElementById('imagePreviewContainer').innerHTML = `
            <img id="imagePreview" src="${e.target.result}" style="max-width:100%;max-height:200px;border-radius:8px">
            <p style="margin:8px 0 0;font-size:0.85rem;color:var(--text-secondary)">📎 ${file.name} (${(file.size/1024).toFixed(0)} KB)</p>
            <button class="btn btn-sm btn-secondary" style="margin-top:8px" onclick="event.stopPropagation();removeSelectedImage()">✕ Xóa ảnh</button>
        `;
    };
    reader.readAsDataURL(file);
}

function removeSelectedImage() {
    selectedImageFile = null;
    document.getElementById('fImage').value = '';
    document.getElementById('fImageFile').value = '';
    document.getElementById('imagePreviewContainer').innerHTML = `
        <div style="text-align:center;padding:30px 20px;color:var(--text-secondary)">
            <div style="font-size:2.5rem;margin-bottom:8px">📷</div>
            <p style="margin:0;font-weight:600">Nhấp để chọn ảnh</p>
            <p style="margin:4px 0 0;font-size:0.85rem;color:var(--text-muted)">Hỗ trợ JPG, PNG, GIF (tối đa 10MB)</p>
        </div>
    `;
}

async function saveRecipe() {
    const title = document.getElementById('fTitle').value.trim();
    if (!title) { toast('Tên công thức không được để trống!', 'error'); return; }

    const saveBtn = document.getElementById('saveRecipeBtn');
    saveBtn.disabled = true;
    saveBtn.textContent = '⏳ Đang lưu...';

    try {
        // Upload image if a new file was selected
        let imagePath = document.getElementById('fImage').value;
        if (selectedImageFile) {
            const formData = new FormData();
            formData.append('file', selectedImageFile);
            const uploadRes = await fetch('/api/recipes/upload-image', { method: 'POST', body: formData });
            const uploadData = await uploadRes.json();
            if (!uploadRes.ok) throw new Error(uploadData.error || 'Lỗi tải ảnh');
            imagePath = uploadData.imagePath;
        }

        const ingredients = [...document.querySelectorAll('#ingredientRows .dynamic-row')].map(row => ({
            name: row.querySelector('.ing-name').value, quantity: row.querySelector('.ing-qty').value, unit: row.querySelector('.ing-unit').value
        })).filter(i => i.name.trim());

        const steps = [...document.querySelectorAll('#stepRows .dynamic-row')].map(row => ({
            description: row.querySelector('.step-desc').value
        })).filter(s => s.description.trim());

        const data = {
            title, description: document.getElementById('fDesc').value,
            categoryId: parseInt(document.getElementById('fCategory').value) || null,
            difficulty: document.getElementById('fDifficulty').value,
            cookTimeMinutes: parseInt(document.getElementById('fCookTime').value) || 30,
            imagePath, ingredients, steps
        };

        if (editingRecipe) {
            await api(`/api/recipes/${editingRecipe.id}`, { method: 'PUT', body: JSON.stringify(data) });
            toast('Cập nhật thành công! ✅');
        } else {
            await api('/api/recipes', { method: 'POST', body: JSON.stringify(data) });
            toast('Tạo công thức thành công! 🎉');
        }
        editingRecipe = null;
        selectedImageFile = null;
        navigate('home');
    } catch (e) {
        toast(e.message, 'error');
        saveBtn.disabled = false;
        saveBtn.textContent = editingRecipe ? '💾 Cập nhật' : '💾 Lưu công thức';
    }
}

// ============ Profile ============
function renderProfile(content, topBar) {
    topBar.innerHTML = '<div class="top-bar"><b>👤 Hồ sơ cá nhân</b></div>';
    content.innerHTML = `
        <div class="profile-card">
            <div class="profile-avatar">${currentUser.displayName.charAt(0).toUpperCase()}</div>
            <div style="text-align:center;margin-bottom:24px">
                <h2>${currentUser.displayName}</h2>
                <p style="color:var(--text-secondary)">${currentUser.email}</p>
                <span class="badge badge-${currentUser.role.toLowerCase()}">${currentUser.role}</span>
            </div>
            <div class="form-group">
                <label>Tên hiển thị</label>
                <input class="form-input" id="profileName" value="${currentUser.displayName}">
            </div>
            <div class="form-group">
                <label>Giới thiệu</label>
                <textarea class="form-input" id="profileBio" rows="3">${currentUser.bio || ''}</textarea>
            </div>
            <button class="btn btn-primary btn-block" onclick="saveProfile()">💾 Lưu thay đổi</button>

            <hr style="margin:32px 0;border-color:var(--border)">
            <h3 style="margin-bottom:16px">🔒 Đổi mật khẩu</h3>
            <div class="form-group"><label>Mật khẩu cũ</label><input class="form-input" id="oldPass" type="password"></div>
            <div class="form-group"><label>Mật khẩu mới</label><input class="form-input" id="newPass" type="password"></div>
            <button class="btn btn-secondary btn-block" onclick="changePassword()">🔑 Đổi mật khẩu</button>

            <hr style="margin:32px 0;border-color:var(--border)">
            <button class="btn btn-danger btn-block" onclick="deleteAccount()">🗑 Xóa tài khoản</button>
        </div>`;
}

async function saveProfile() {
    try {
        currentUser = await api('/api/auth/profile', {
            method: 'PUT',
            body: JSON.stringify({ displayName: document.getElementById('profileName').value, bio: document.getElementById('profileBio').value })
        });
        toast('Cập nhật hồ sơ thành công! ✅');
        renderApp();
    } catch (e) { toast(e.message, 'error'); }
}

async function changePassword() {
    try {
        await api('/api/auth/change-password', {
            method: 'POST',
            body: JSON.stringify({ oldPassword: document.getElementById('oldPass').value, newPassword: document.getElementById('newPass').value })
        });
        toast('Đổi mật khẩu thành công! 🔑');
        document.getElementById('oldPass').value = '';
        document.getElementById('newPass').value = '';
    } catch (e) { toast(e.message, 'error'); }
}

async function deleteAccount() {
    if (!confirm('Bạn có chắc muốn xóa tài khoản? Hành động này không thể hoàn tác!')) return;
    try {
        await api('/api/auth/account', { method: 'DELETE' });
        currentUser = null;
        renderAuth();
    } catch (e) { toast(e.message, 'error'); }
}

// ============ Settings ============
function renderSettings(content, topBar) {
    topBar.innerHTML = '<div class="top-bar"><b>🎨 Cài đặt</b></div>';
    const isDark = document.documentElement.getAttribute('data-theme') === 'dark';
    content.innerHTML = `
        <div class="settings-card">
            <h2 style="margin-bottom:24px">🎨 Giao diện</h2>
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:24px">
                <div>
                    <strong>Chế độ tối</strong>
                    <p style="font-size:0.85rem;color:var(--text-secondary)">Giảm ánh sáng xanh, dễ chịu cho mắt</p>
                </div>
                <label class="toggle-switch">
                    <input type="checkbox" ${isDark ? 'checked' : ''} onchange="toggleDarkMode(this.checked)">
                    <span class="toggle-slider"></span>
                </label>
            </div>
            <hr style="border-color:var(--border);margin:20px 0">
            <h2 style="margin-bottom:16px">ℹ️ Về ứng dụng</h2>
            <p>NấuĂn - Ứng dụng chia sẻ công thức nấu ăn</p>
            <p style="color:var(--text-secondary)">Phiên bản: 1.0.0 • Java 17 + Spring Boot</p>
            <p style="color:var(--text-muted);margin-top:4px">Đồ án môn học - 2026</p>
        </div>`;
}

function toggleDarkMode(enabled) {
    document.documentElement.setAttribute('data-theme', enabled ? 'dark' : 'light');
    localStorage.setItem('theme', enabled ? 'dark' : 'light');
}

// ============ Admin Panel ============
async function renderAdmin(content, topBar) {
    topBar.innerHTML = '<div class="top-bar"><b>⚙️ Bảng Quản Trị</b></div>';
    try {
        const stats = await api('/api/admin/stats');
        const users = await api('/api/admin/users');

        content.innerHTML = `
            <h2 class="page-title">📊 Thống kê</h2>
            <div class="stats-grid">
                <div class="stat-card"><div class="stat-value">${stats.totalUsers}</div><div class="stat-label">👥 Người dùng</div></div>
                <div class="stat-card" style="border-left-color:var(--secondary)"><div class="stat-value" style="color:var(--secondary)">${stats.totalRecipes}</div><div class="stat-label">📖 Công thức</div></div>
                <div class="stat-card" style="border-left-color:var(--info)"><div class="stat-value" style="color:var(--info)">${stats.totalViews}</div><div class="stat-label">👁 Lượt xem</div></div>
            </div>

            <h2 class="page-title">👥 Quản lý người dùng</h2>
            <table class="data-table">
                <thead><tr><th>ID</th><th>Email</th><th>Tên</th><th>Vai trò</th><th>Trạng thái</th><th>Hành động</th></tr></thead>
                <tbody>
                    ${users.map(u => `
                        <tr>
                            <td>${u.id}</td>
                            <td>${u.email}</td>
                            <td>${u.displayName}</td>
                            <td><span class="badge badge-${u.role.toLowerCase()}">${u.role}</span></td>
                            <td><span class="badge badge-${u.isLocked ? 'locked' : 'active'}">${u.isLocked ? '🔒 Khóa' : '✅ Active'}</span></td>
                            <td>
                                <button class="btn btn-sm btn-secondary" onclick="adminToggleLock(${u.id})">${u.isLocked ? '🔓' : '🔒'}</button>
                                <button class="btn btn-sm btn-secondary" onclick="adminChangeRole(${u.id}, '${u.role}')">👤</button>
                                <button class="btn btn-sm btn-danger" onclick="adminDeleteUser(${u.id})">🗑</button>
                            </td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>`;
    } catch (e) { content.innerHTML = `<div class="empty-state"><div class="emoji">🔒</div><h3>${e.message}</h3></div>`; }
}

async function adminToggleLock(id) {
    await api(`/api/admin/users/${id}/toggle-lock`, { method: 'PUT' });
    toast('Đã cập nhật');
    navigate('admin');
}

async function adminChangeRole(id, currentRole) {
    const role = prompt('Nhập vai trò mới (USER / MANAGER / ADMIN):', currentRole);
    if (role && ['USER', 'MANAGER', 'ADMIN'].includes(role.toUpperCase())) {
        await api(`/api/admin/users/${id}/role`, { method: 'PUT', body: JSON.stringify({ role: role.toUpperCase() }) });
        toast('Đã đổi vai trò');
        navigate('admin');
    }
}

async function adminDeleteUser(id) {
    if (!confirm('Xác nhận xóa user?')) return;
    await api(`/api/admin/users/${id}`, { method: 'DELETE' });
    toast('Đã xóa');
    navigate('admin');
}

// ============ Init on Load ============
document.addEventListener('DOMContentLoaded', () => {
    const savedTheme = localStorage.getItem('theme');
    if (savedTheme) document.documentElement.setAttribute('data-theme', savedTheme);
    init();
});
