(function () {
    var sentinel = document.getElementById("feed-sentinel");
    if (!sentinel) return;

    var loading = false;
    var page = parseInt(sentinel.dataset.page || "1", 10);
    var hasMore = sentinel.dataset.hasMore === "true";
    var feedList = document.getElementById("feed-list");
    var ctx = sentinel.dataset.ctx || "";

    if (!hasMore || !feedList) return;

    var observer = new IntersectionObserver(function (entries) {
        entries.forEach(function (entry) {
            if (entry.isIntersecting && !loading && hasMore) {
                loadNext();
            }
        });
    }, { rootMargin: "200px" });

    observer.observe(sentinel);

    function loadNext() {
        loading = true;
        var nextPage = page + 1;
        fetch(ctx + "/feed?page=" + nextPage + "&partial=1")
            .then(function (r) { return r.text(); })
            .then(function (html) {
                if (!html.trim()) {
                    hasMore = false;
                    return;
                }
                var temp = document.createElement("div");
                temp.innerHTML = html;
                var items = temp.querySelectorAll(".feed-item");
                var newSentinel = temp.querySelector("#feed-sentinel");

                items.forEach(function (el) {
                    feedList.insertBefore(el, sentinel);
                });

                if (newSentinel) {
                    page = parseInt(newSentinel.dataset.page || String(nextPage), 10);
                    hasMore = newSentinel.dataset.hasMore === "true";
                    sentinel.dataset.page = String(page);
                    sentinel.dataset.hasMore = String(hasMore);
                } else {
                    hasMore = false;
                }
            })
            .catch(function () { hasMore = false; })
            .finally(function () { loading = false; });
    }
})();
