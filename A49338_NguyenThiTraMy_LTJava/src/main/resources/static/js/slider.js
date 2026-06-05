/**
 * Slider ảnh tự động cho trang chủ — đổi ảnh mỗi 4 giây.
 */
(function () {
    const slider = document.getElementById("heroSlider");
    if (!slider) return;

    const slides = slider.querySelectorAll(".slide");
    const dots = slider.querySelectorAll(".dot");
    if (slides.length === 0) return;

    let chiSo = 0;
    const thoiGianDoi = 2500;
    let boDem = null;

    function hienAnh(index) {
        chiSo = (index + slides.length) % slides.length;
        slides.forEach((anh, i) => anh.classList.toggle("active", i === chiSo));
        dots.forEach((cham, i) => cham.classList.toggle("active", i === chiSo));
    }

    function tiepTheo() {
        hienAnh(chiSo + 1);
    }

    function batTuDong() {
        dungTuDong();
        boDem = setInterval(tiepTheo, thoiGianDoi);
    }

    function dungTuDong() {
        if (boDem) clearInterval(boDem);
    }

    dots.forEach((cham) => {
        cham.addEventListener("click", () => {
            hienAnh(Number(cham.dataset.index));
            batTuDong();
        });
    });

    slider.addEventListener("mouseenter", dungTuDong);
    slider.addEventListener("mouseleave", batTuDong);

    batTuDong();
})();
