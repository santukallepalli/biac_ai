$(document).ready(function()
{
    $('#clickmewow').click(function()
    {
        $('#radio1003').attr('checked', 'checked');
    });
})
$('#dtHorizontalExample').DataTable({
"scrollX": true
});

function myDate1() {
var checkBox = document.getElementById("myCheck");
var text = document.getElementById("ofcdate");
if (checkBox.checked == true){
text.style.display = "block";
} else {
text.style.display = "none";
}
}
function myDate2() {
var checkBox = document.getElementById("myCheck2");
var text = document.getElementById("ofcdate2");
if (checkBox.checked == true){
text.style.display = "block";
} else {
text.style.display = "none";
}
}

$(document).ready(function(){
$('#purpose').on('change', function() {
if ( this.value == '1')
{
   
$("#signup, #signup2, #signup3,#signup4").hide().css("display", "none");
$("#signup1").toggle().css("display", "block");
}
else  if ( this.value == '2')
{
$("#signup, #signup1, #signup3,#signup4").hide().css("display", "none");
$("#signup2").toggle().css("display", "block");
}
else  if ( this.value == '3')
{
$("#signup, #signup2, #signup1,#signup4").hide().css("display", "none");
$("#signup3").toggle().css("display", "block");
}
else  if ( this.value == '4')
{
$("#signup, #signup2, #signup3,#signup1").hide().css("display", "none");
$("#signup4").toggle().css("display", "block");
}

else  
{
$("#signup").show();
$("#signup1, #signup2, #signup3, #signup4").toggle().css("display", "none");
}

});
});

