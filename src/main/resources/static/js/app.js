// 雷蒙德公司人力资源管理系统
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('.alert-success, .alert-danger').forEach(function (el) {
        window.setTimeout(function () {
            el.style.transition = 'opacity 0.4s ease';
            el.style.opacity = '0.75';
        }, 5000);
    });
});
