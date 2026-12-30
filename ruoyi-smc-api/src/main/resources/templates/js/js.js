$(function(){
    $(".goHome").click(function () {
        window.location.href="https://__REDACTED_DOMAIN__/"
    })
    $(".follow").click(function () {
        $(this).toggleClass("active")
    })
    $(".popup_open").click(function () {
        $(".popup").css({"display":"flex"})
    })
    $(".popup_close").click(function () {
        $(".popup").css({"display":"none"})
    })
})