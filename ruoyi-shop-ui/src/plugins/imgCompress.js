import Vue from 'vue'
export function imgCompress(file, callback) {
    //console.log('file',file)
    let Orientation;
    //去获取拍照时的信息，解决拍出来的照片旋转问题
    //   Exif.getData(file, function(){
    //       Orientation = Exif.getTag(this, 'Orientation');
    //   });
    // 看支持不支持FileReader 
    if (!file || !window.FileReader) {
        console.log('no window.FileReader');
        return
    }

    if (/^image/.test(file.type)) {
        // 创建一个reader
        let reader = new FileReader();
        // 将图片2将转成 base64 格式
        reader.readAsDataURL(file);
        // 读取成功后的回调
        reader.onloadend = function () {
            let result = this.result;
            imgfun(Orientation, callback, this.result)

        }
    } else {
        imgfun(Orientation, callback, file)
    }
}
function imgfun(Orientation, callback, result) {
    let img = new Image();
    img.src = result;
    //判断图片是否大于200K,是就直接上传，反之压缩图片
    // console.log('this.result.length:',this.result.length)
    // 大约大了305左右
    if (result.length <= (500 * 1024)) {
        // callback && callback(file);
        let quality = 0.9
        img.onload = function () {
            let data = compress(img, Orientation, quality);
            let imgBlob = dataURLtoBlob(data)
            callback && callback(imgBlob);
        }
    } else {
        let quality = 0.5
        if (result.length <= (1324 * 1024)) {
            quality = 0.9
        }
        img.onload = function () {
            let data = compress(img, Orientation, quality);
            let imgBlob = dataURLtoBlob(data)
            //console.log('imgBlob',imgBlob)
            // 轉form-data
            callback && callback(imgBlob);
        }
    }
}

function drawWaterMark(
    dom,
    text = 'Allweather',
    rotate = 45,
    color = '#CCCDCF',
    fontSize = 17,
    gap = 20
) {

    const ctx = dom.getContext('2d')
    ctx.font = `${fontSize}px 'PingFang SC'`
    ctx.fillStyle = color;
    let horizontalWidth = ctx.measureText(text).width
    horizontalWidth = Math.sqrt(horizontalWidth * horizontalWidth / 2) + fontSize

    const draw = (x, y) => {
        ctx.save();
        ctx.translate(x, y);
        ctx.rotate(-rotate / 180 * Math.PI);
        ctx.fillText(text, 0, 0);
        ctx.restore();
    }

    const width = dom.width
    const height = dom.height
    for (let i = 0; i < width; i += horizontalWidth + gap) {
        for (let j = 0; j < height; j += horizontalWidth + gap) {
            draw(i, j)
        }
    }

}

function compress(img, Orientation, quality) {
    let canvas = document.createElement("canvas");
    let ctx = canvas.getContext('2d');
    //瓦片canvas
    let tCanvas = document.createElement("canvas");
    let tctx = tCanvas.getContext("2d");
    let initSize = img.src.length;
    let width = img.width;
    let height = img.height;
    //如果图片大于四百万像素，计算压缩比并将大小压至400万以下
    let ratio;
    if ((ratio = width * height / 4000000) > 1) {
        console.log("大于400万像素")
        ratio = Math.sqrt(ratio);
        width /= ratio;
        height /= ratio;
    } else {
        ratio = 1;
    }
    canvas.width = width;
    canvas.height = height;
    //        铺底色
    ctx.fillStyle = "#fff";
    ctx.fillRect(0, 0, canvas.width, canvas.height);
    //如果图片像素大于100万则使用瓦片绘制
    let count;
    if ((count = width * height / 1000000) > 1) {
        console.log("超过100W像素");
        count = ~~(Math.sqrt(count) + 1); //计算要分成多少块瓦片
        //            计算每块瓦片的宽和高
        let nw = ~~(width / count);
        let nh = ~~(height / count);
        tCanvas.width = nw;
        tCanvas.height = nh;
        for (let i = 0; i < count; i++) {
            for (let j = 0; j < count; j++) {
                tctx.drawImage(img, i * nw * ratio, j * nh * ratio, nw * ratio, nh * ratio, 0, 0, nw, nh);
                ctx.drawImage(tCanvas, i * nw, j * nh, nw, nh);
            }
        }
    } else {
        ctx.drawImage(img, 0, 0, width, height);
    }
    //水印
    // drawWaterMark(canvas)

    //修复ios上传图片的时候 被旋转的问题
    //   if(Orientation != "" && Orientation != 1){
    //     switch(Orientation){
    //       case 6://需要顺时针（向左）90度旋转
    //           this.rotateImg(img,'left',canvas);
    //           break;
    //       case 8://需要逆时针（向右）90度旋转
    //           this.rotateImg(img,'right',canvas);
    //           break;
    //       case 3://需要180度旋转
    //           this.rotateImg(img,'right',canvas);//转两次
    //           this.rotateImg(img,'right',canvas);
    //           break;
    //     }
    //   }

    //进行最小压缩
    console.log('quality:', quality)
    let ndata = canvas.toDataURL('image/jpeg', quality);
    console.log('压缩前：' + initSize);
    console.log('压缩后：' + ndata.length);
    console.log('压缩率：' + ~~(100 * (initSize - ndata.length) / initSize) + "%");
    tCanvas.width = tCanvas.height = canvas.width = canvas.height = 0;
    return ndata;
}

function rotateImg(img, direction, canvas) {
    //最小与最大旋转方向，图片旋转4次后回到原方向    
    const min_step = 0;
    const max_step = 3;
    if (img == null) return;
    //img的高度和宽度不能在img元素隐藏后获取，否则会出错    
    let height = img.height;
    let width = img.width;
    let step = 2;
    if (step == null) {
        step = min_step;
    }
    if (direction == 'right') {
        step++;
        //旋转到原位置，即超过最大值    
        step > max_step && (step = min_step);
    } else {
        step--;
        step < min_step && (step = max_step);
    }
    //旋转角度以弧度值为参数    
    let degree = step * 90 * Math.PI / 180;
    let ctx = canvas.getContext('2d');
    switch (step) {
        case 0:
            canvas.width = width;
            canvas.height = height;
            ctx.drawImage(img, 0, 0);
            break;
        case 1:
            canvas.width = height;
            canvas.height = width;
            ctx.rotate(degree);
            ctx.drawImage(img, 0, -height);
            break;
        case 2:
            canvas.width = width;
            canvas.height = height;
            ctx.rotate(degree);
            ctx.drawImage(img, -width, -height);
            break;
        case 3:
            canvas.width = height;
            canvas.height = width;
            ctx.rotate(degree);
            ctx.drawImage(img, -width, 0);
            break;
    }
}

function dataURLtoBlob(dataurl) {
    var arr = dataurl.split(','), mime = arr[0].match(/:(.*?);/)[1],
        bstr = atob(arr[1]), n = bstr.length, u8arr = new Uint8Array(n);
    while (n--) {
        u8arr[n] = bstr.charCodeAt(n);
    }
    //console.log('arr[0]',arr[0])
    return new Blob([u8arr], { type: mime });
}