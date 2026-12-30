
//连接打印服务
export function connect() {
  if (!window.WebSocket) {
    return connected;
  }
  ws = new WebSocket('ws://localhost:1808');
  //连接成功事件
  ws.onopen = function () {
    connected = true;
    connectRetryCount = 0;
  }

  //连接失败时，重连
  ws.onclose = function () {
    connected = false;
    connectRetryCount++;
    setTimeout(() => {
      connect()
    }, 500 * connectRetryCount)
  }
  //接收服务端数据返回
  ws.onmessage = receiveMsg => {
    webSocketOnMessage(receiveMsg)
  }
}

export function informationProcessing(receiveContent) {
  console.log(receiveContent)
  console.log("dddd")
  //打印状态
  let printerStatus;
  if (receiveContent.startsWith("OpenPort:")) {//打开端口，返回格式：OpenPort:状态码
    printerStatus = parseInt(receiveContent.replace("OpenPort:", ""));
    if (printerStatus !== 0) {//0是打印机状态正常
      status = printerStatus;
      return errorMsg = "打印机端口异常，请重启打印服务及打印机。错误代码：" + printerStatus;
    }
  } else if (receiveContent.startsWith("OpenPortUsbSN:")) { //打开指定打印机主板序号的端口，返回格式：OpenPortUsbSN:主板序号||状态码
    const returnArray = receiveContent.split("||");//分割字符串
    if (returnArray.length > 1) {
      let printermbsn = parseInt(returnArray[0].replace("OpenPortUsbSN:", ""));
      printerStatus = parseInt(returnArray[1]);//状态码
      if (printerStatus !== 0) {//0是打印机状态正常
        status = printerStatus;
        return errorMsg = "打印机（" + printermbsn + "）端口异常，请重启打印服务及打印机。错误代码：" + printerStatus;
      }
    } else {
      return errorMsg = "OpenPortUsbSN返回格式异常：" + receiveContent;
    }
  } else if (receiveContent.startsWith("PrinterStatus_USB:")) { //打印机状态码
    printerStatus = parseInt(receiveContent.replace("PrinterStatus_USB:", ""));
    if (printerStatus !== 0) { //0是打印机状态正常
      let statusMsg = "";
      if (printerStatus === 88)
        statusMsg = "打印机已经暂停，请按[暂停]按键，再重新打印!";
      else if (printerStatus === 82)
        statusMsg = "打印机碳带错误，请重新安装碳带后按[取消]按键，再重新打印!";
      else if (printerStatus === 83)
        statusMsg = "打印机标签错误，请重新安装标签后按[取消]按键，再重新打印!";
      else if (printerStatus === 90)
        statusMsg = "RFID标签读写错误，请按[取消]按键，再重新打印!";
      else if (printerStatus === 91 || printerStatus === 92)
        statusMsg = "RFID标签校准错误，请按[取消]按键，再重新打印!";
      else if (printerStatus === -1007)
        statusMsg = "打印机端口异常，请检查打印机是否正常连接且已开机。";
      else {
        status = printerStatus;
        return errorMsg = "打印机状态异常，错误代码：" + printerStatus;
      }
      return errorMsg = "打印机状态异常：" + statusMsg;
    } else {//打印机状态正常
      if (numberPrinted < numberPrintneed) {
        this.printLabel(1);//打印标签
      } /*else {
          alert("已打印完 " + this.numberPrinted + " 张标签。");
        }*/
    }
  } else if (receiveContent.startsWith("ZM_PrintLabel_Preview:")) { //返回的标签预览图片数据
    let imageBase64String = receiveContent.replace("ZM_PrintLabel_Preview:", "");
    if (imageBase64String.length > 0) {
      imgBase64String = imageBase64String;//赋值图片的Base64字符串数据
    }
  } else if (receiveContent.startsWith("ZM_PrintLabel_R Complete:")) { //打印完成
    //返回数据格式：ZM_PrintLabel_R Complete:0||EPC:XXXXXXXX
    //EPC:后面的数据为写入当前标签EPC的数据

    let printReturnCode = -1;//打印返回状态
    let writeToEPC = "";//写入EPC的数据

    let returnArray = receiveContent.split("||");//分割字符串
    if (returnArray.length > 1) {
      printReturnCode = parseInt(returnArray[0].replace("ZM_PrintLabel_R Complete:", ""));
      writeToEPC = parseInt(returnArray[1].replace("EPC:", ""));
    } else {
      printReturnCode = parseInt(receiveContent.replace("ZM_PrintLabel_R Complete:", ""));
    }
    if (printReturnCode !== 0) { //0是打印机状态正常
      return errorMsg = "打印机状态异常，请重启打印机。错误代码：" + printReturnCode;
    } else {
      numberPrinted++;
      ws.send('ZM_GetPrinterStatus_USB|500');//查询USB打印机状态
    }
  }
}

export function connectPrinter() {//连接打印机
  if (this.ws != null) {//如果已经有连接，则断开后重新连接
    ws.close();
    ws = null;
  }
  connect();//连接打印服务
  //设置0.5秒后查询连接的打印机。connection后不能即刻查询，此时wsocket的状态是正在连接
  setTimeout(function () {
    ws.send("ZM_GetPrinterNameAndSN");//查询当前连接的打印机
  }, 500);
}

export function printStart(printaction) { //向打印服务发送消息
  if (this.ws == null) {
    return errorMsg = "请先连接打印服务！";
  }
  if (printaction === 0)
    this.printLabel(printaction);//预览标签
  else {
    numberPrinted = 0;
    ws.send('ZM_GetPrinterStatus_USB|500');//查询USB打印机状态，调用此函数后将进入wsocket.onmessage处理
  }
}

//打印标签
//参数printaction值为0是预览标签，值为1是打印标签
export function printLabel(printaction, productName, productCode, productImg) {
  if (printaction === 1) {
    ws.send('OpenPort|255');//打开端口，仅当连接一台打印机时
  }

  ws.send('ZM_ClearBuffer');//清空打印机原来参数，这个参数一定要在设置之前
  ws.send('ZM_SetPrintSpeed|' + printSpeed);//设置速度
  ws.send('ZM_SetDarkness|' + printDarkness);//设置黑度

  ws.send('ZM_SetLabelHeight|' + labelheight_dots + '|' + gapheight_dots);//设置标签高度和间隙
  ws.send('ZM_SetLabelWidth|' + labelwidth_dots);//设置标签宽度

  //TrueType文字
  ws.send('ZM_DrawTextTrueTypeW|' + parseInt(8.67 * dotspermm + 0.5) + '|' + parseInt(2.97 * dotspermm + 0.5) + '|39|0|宋体|1|600|0|0|0|A1|' + productName);
  //一维条码
  ws.send('ZM_DrawBarcode|' + parseInt(9.09 * dotspermm + 0.5) + '|' + parseInt(6.12 * dotspermm + 0.5) + '|0|1|3|3|90|B|' + productCode);//一维条码

  //图片
  let imageBase64 = productImg;
  ws.send('PrintBase64Image|' + parseInt(45 * dotspermm + 0.5) + '|' + parseInt(1 * dotspermm + 0.5) + '|' + parseInt(10 * dotspermm + 0.5) + '|' + parseInt(6 * dotspermm + 0.5) + '|' + imageBase64);//图片左上角的起始坐标X，Y，图片的宽度、高度、最后是图片的Base64字符串


  //超高频RFID写入
  let assCode = "20210129000" + numberPrinted;
  ws.send('ZM_RW_RfidFormat|1|0|0|' + assCode.length / 2 + '|1|' + assCode);//以16进制格式写入RFID EPC区数据

  //开始打印或预览
  if (printaction === 0)
    ws.send('ZM_PrintLabel_Preview|' + printDPI + '|0|1');//预览标签。参数1为打印机分辨率；参数2为图片的宽度（高度自动按比例缩放），如果参数2值为0则原始尺寸；参数3为边框的粗细，0为不画边框。
  else {
    ws.send('ZM_PrintLabel|1|1');//打印普通标签，后面的参数是打印数量及复制份数
  }

  ws.send('ClosePort');//关闭端口
}

//数据接收
export function webSocketOnMessage(e){
  receiveContent = e.data;
  return receiveContent
}


//连接服务器的socket对象
let ws = null;
//存储回调函数
let callBackMapping = null;
//标识是否连接成功
let connected = false;
//记录重试次数
let sendRetryCount = 0;
//重新连接尝试的次数
let connectRetryCount = 0;


//设置打印机分辨率及标签尺寸，注意函数内的参数单位是点（dot），需要根据打印机分辨率将毫米（mm）换算为点（dot）。
let printDPI = 300; //打印机的分辨率
let labelwidth = 73;//标签宽度，单位是mm，注意换算
let labelheight = 21;//标签高度，单位是mm，注意换算
let gapheight = 2;//标签间隙，单位是mm，注意换算。如果这里设置为0，则打印机认为是连续纸。

let dotspermm = printDPI / 25.4;//1mm换算为dot的数量
let labelheight_dots = parseInt(labelheight * dotspermm + 0.5); //标签高度，单位是dot，四舍五入
let labelwidth_dots = parseInt(labelwidth * dotspermm + 0.5); //标签宽度，单位是dot，四舍五入
let gapheight_dots = parseInt(gapheight * dotspermm + 0.5); //标签间隙，单位是dot，四舍五入

let printSpeed = 4; //打印速度，值范围2~8，单位是英寸每秒
let printDarkness = 10; //打印黑度，值范围0~20，值越大，打印温度越高

let numberPrintneed = 1;//需要打印数量
let numberPrinted = 0;//已经打印的数量
//服务端回传信息
let receiveContent = 'aaa';

//打印机状态
let status = 0;

let errorMsg = '';

let imgBase64String = '';

export default {
  //标识是否连接成功
  connected,
  //记录重试次数
  sendRetryCount,
  //重新连接尝试的次数
  connectRetryCount,
  numberPrintneed,//需要打印数量
  numberPrinted,//已经打印的数量
  //服务端回传信息
  receiveContent,

  //打印机状态
  status,

  errorMsg,

  imgBase64String,
}
