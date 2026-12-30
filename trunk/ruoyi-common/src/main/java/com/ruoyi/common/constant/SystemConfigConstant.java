package com.ruoyi.common.constant;

public class SystemConfigConstant {

    /*
      文件上傳大小最大值
     */
//    public static final String FILE_MAX_SIZE = "file.max.size";

    /**
     * FTP服务器的ip键
     */
    public static final String FTP_SERVER_IP = "ftp.server.ip";

    /**
     * FTP服务器的port键
     */
    public static final String FTP_SERVER_PORT = "ftp.server.port";

    /**
     * FTP服务器的user键
     */
    public static final String FTP_SERVER_USER = "ftp.server.user";

    /**
     * FTP服务器的password键
     */
    public static final String FTP_SERVER_PASSWORD = "ftp.server.password";

    /**
     * FTP服务器的downloadPath键
     */
    public static final String FTP_SERVER_DOWNLOAD_PATH = "ftp.server.downloadPath";

    /**
     * FTP服务器的localPath键
     */
    public static final String FTP_SERVER_LOCAL_PATH = "ftp.server.localPath";

    /**
     * FTP服务器的streetZh键
     */
    public static final String FTP_SERVER_STREET_ZH = "ftp.server.streetZh";

    /**
     * FTP服务器的streetEn键
     */
    public static final String FTP_SERVER_STREET_EN = "ftp.server.streetEn";

    /**
     * FTP服务器的streetPt键
     */
    public static final String FTP_SERVER_STREET_PT = "ftp.server.streetPt";

    /**
     * FTP服务器的activityZh键
     */
    public static final String FTP_SERVER_ACTIVITY_ZH = "ftp.server.activityZh";

    /**
     * FTP服务器的activityEn键
     */
    public static final String FTP_SERVER_ACTIVITY_EN = "ftp.server.activityEn";

    /**
     * FTP服务器的activityPt键
     */
    public static final String FTP_SERVER_ACTIVITY_PT = "ftp.server.activityPt";

    /**
     * FTP服务器的foodZh键
     */
    public static final String FTP_SERVER_FOOD_ZH = "ftp.server.foodZh";

    /**
     * FTP服务器的foodEn键
     */
    public static final String FTP_SERVER_FOOD_EN = "ftp.server.foodEn";

    /**
     * FTP服务器的foodPt键
     */
    public static final String FTP_SERVER_FOOD_PT = "ftp.server.foodPt";

    /**
     * FTP服务器的gateZh键
     */
    public static final String FTP_SERVER_GATE_ZH = "ftp.server.gateZh";

    /**
     * FTP服务器的gateEn键
     */
    public static final String FTP_SERVER_GATE_EN = "ftp.server.gateEn";

    /**
     * FTP服务器的gatePt键
     */
    public static final String FTP_SERVER_GATE_PT = "ftp.server.gatePt";

    /**
     * 是否开启使用系统用户密码
     */
    public static final String OPEN_SYSTEM_USER_PASSWORD = "open.system.user.password";

    /**
     * 是否開啟登錄驗證碼
     */
    public static final String IS_OPEN_LOGIN_QRCODE = "is.open.login.qrcode";

    /**
     * 短信驗證碼有效時間
     */
    public static final String SMS_CODE_VALIDATE_TIME = "sms.code.validate.time";
    /**
     * 短信驗證碼獲取間隔
     */
    public static final String SMS_CODE_RE_OBTAIN_TIME_INTERVAL = "sms.code.re-obtain.time.interval";

    public static final String SMS_URL_KEY = "ectone.sms.url";
    public static final String SMS_MERID_KEY = "ectone.sms.merId";
    public static final String SMS_SECRETKEY_KEY = "ectone.sms.secretKey";
    public static final String SMS_MESSAGE_TEMPLATE_ZH_KEY = "ectone.sms.messageTemplate.zh";
    public static final String SMS_MESSAGE_TEMPLATE_EN_KEY = "ectone.sms.messageTemplate.en";
    public static final String SMS_IS_SEND_SMS = "is.send.sms";
    /**
     * 物流短信通知
     */
    public static final String SMS_IS_SEND_LOGISTICS_INFORM_SMS = "is.send.logistics.inform.sms";
    public static final String SMS_MESSAGE_LOGISTICS_INFORM_TEMPLATE_ZH_KEY = "logistics.inform.sms.messageTemplate.zh";
    /**
     * 税率设置参数
     */
    public static final String BONDED_TARIFF_RATE = "bonded.tariff.rate";
    public static final String BONDED_TARIFF_RATE_DISCOUNT = "bonded.tariff.rate.discount";
    public static final String BONDED_VAT_RATE = "bonded.vat.rate";
    public static final String BONDED_VAT_RATE_DISCOUNT = "bonded.vat.rate.discount";
    public static final String BONDED_CONSUMPTION_RATE = "bonded.consumption.rate";
    public static final String BONDED_CONSUMPTION_RATE_DISCOUNT = "bonded.consumption.rate.discount";
    public static final String DOMESTIC_TARIFF_RATE = "domestic.tariff.rate";
    public static final String DOMESTIC_TARIFF_RATE_DISCOUNT = "domestic.tariff.rate.discount";
    public static final String DOMESTIC_VAT_RATE = "domestic.vat.rate";
    public static final String DOMESTIC_VAT_RATE_DISCOUNT = "domestic.vat.rate.discount";
    public static final String DOMESTIC_CONSUMPTION_RATE = "domestic.consumption.rate";
    public static final String DOMESTIC_CONSUMPTION_RATE_DISCOUNT = "domestic.consumption.rate.discount";
    public static final String OVERSEAS_TARIFF_RATE = "overseas.tariff.rate";
    public static final String OVERSEAS_TARIFF_RATE_DISCOUNT = "overseas.tariff.rate.discount";
    public static final String OVERSEAS_VAT_RATE = "overseas.vat.rate";
    public static final String OVERSEAS_VAT_RATE_DISCOUNT = "overseas.vat.rate.discount";
    public static final String OVERSEAS_CONSUMPTION_RATE = "overseas.consumption.rate";
    public static final String OVERSEAS_CONSUMPTION_RATE_DISCOUNT = "overseas.consumption.rate.discount";

    /**
     * 积分规则参数
     */
    public static final String LOGIN_EVERY_DAY = "login.every.day";
    public static final String PRODUCT_COMMENT = "product.comment";
    public static final String MEMBER_REGISTER = "member.register";
    public static final String ORDER_CHANGE_INTEGRATION = "order.change.integration";
    public static final String DEDUCTION_PER_AMOUNT = "deduction.per.amount";
    public static final String MAX_PERCENT_PER_ORDER = "max.percent.per.order";
    public static final String USE_UNIT = "use.unit";
    public static final String COUPON_STATUS = "coupon.status";

    /**
     * 是否开启多语言
     */
    public static final String IS_OPEN_MULTIPLE_LANGUAGE = "is.open.multiple.language";


    /**
     * 国内仓订单金额超过设置的限额需要先进行实名认证才能下单
     */
    public static final String DOMESTIC_AUTH_ORDER_AMOUNT = "domestic.auth.order.amount";

    /**
     * 海外仓订单金额超过设置的限额需要先进行实名认证才能下单
     */
    public static final String OVERSEAS_AUTH_ORDER_AMOUNT = "overseas.auth.order.amount";

    /**
     * 订单金额需要超过设置的限额才能选择银行汇款这种支付方式
     */
    public static final String BANK_TRANSFER_LIMIT_AMOUNT = "bank.transfer.limit.amount";

    /**
     * 保税仓单笔最大交易金额
     */
    public static final String BONDED_MAX_AMOUNT = "bonded_max_amount";

    /**
     * 国内仓单笔最大交易金额
     */
    public static final String DOMESTIC_MAX_AMOUNT = "domestic_max_amount";

    /**
     * 海外仓单笔最大交易金额
     */
    public static final String OVERSEAS_MAX_AMOUNT = "overseas_max_amount";
    /**
     * 银行汇款订单超过 XXXX  小时 未付款，订单自动关闭
     */
    public static final String BANK_ORDER_MAX_TIME = "bank.order.max.time";
    /**
     * 自提订单二维码 XXXX 小时 失效
     */
    public static final String SELF_QRCODE_MAX_TIME = "self.qrcode.max.time";
    /**
     * 分销商分成比例 最大为 X %
     */
    public static final String DISTRIBUTOR_PROFIT_MAX = "distributor.profit.max";

    /**
     * 退款商品最大天数寄回
     */
    public static final String REFUND_MAX_BACK = "refund_max_back";

    /**
     * 自提订单 N 小时后才能提货
     */
    public static final String SELF_ORDER_TAKE = "self_order_take";

    /**
     * 自提订单提前 N 小时通知仓库出仓
     */
    public static final String SELF_ORDER_OUT = "self_order_out";

    /**
     * 自提订单提货时间超过 N 小时失效
     */
    public static final String SELF_ORDER_invalid = "self_order_invalid";

    /**
     * 公司名称(保税仓)
     */
    public static final String ORDER_COMPANY = "order_company";

    /**
     * 开户行(保税仓)
     */
    public static final String ORDER_DEPOSIT = "order_deposit";

    /**
     * 银行账号(保税仓)
     */
    public static final String ORDER_BANK_ACCOUNT = "order_bank_account";

    /**
     * 公司名称(国内仓)
     */
    public static final String ORDER_COMPANY_DOMESTIC = "order_company_domestic";

    /**
     * 开户行(国内仓)
     */
    public static final String ORDER_DEPOSIT_DOMESTIC = "order_deposit_domestic";

    /**
     * 银行账号(国内仓)
     */
    public static final String ORDER_BANK_ACCOUNT_DOMESTIC = "order_bank_account_domestic";

    /**
     * 公司名称(海外仓)
     */
    public static final String ORDER_COMPANY_DOMESTIC_OVERSEAS = "order_company_overseas";

    /**
     * 开户行(海外仓)
     */
    public static final String ORDER_DEPOSIT_DOMESTIC_OVERSEAS = "order_deposit_overseas";

    /**
     * 银行账号(海外仓)
     */
    public static final String ORDER_BANK_ACCOUNT_DOMESTIC_OVERSEAS = "order_bank_account_overseas";

    /**
     * pos机app版本号
     */
    public static final String APP_VERSION = "app.version";

    /**
     * pos机app版本号
     */
    public static final String APP_MAX_VERSION = "app.max.version";

    /**
     * pos机app版本号
     */
    public static final String APP_MIN_VERSION = "app.min.version";

    /**
     * pos机app下载路径
     */
    public static final String APP_DOWNLOAD_PATH = "app.download.path";

    /**
     * pos机加解密key
     */
    public static final String POS_ENCRYPT_KEY = "pos.encrypt.key";


    /**
     * pos机app版本号
     */
    public static final String SMC_VERSION = "smc.version";

    /**
     * smc机app版本号
     */
    public static final String SMC_MAX_VERSION = "smc.max.version";

    /**
     * smc app版本号
     */
    public static final String SMC_MIN_VERSION = "smc.min.version";

    /**
     * smc app下载路径
     */
    public static final String SMC_DOWNLOAD_PATH = "smc.download.path";

    /**
     * smc机app版本号
     */
    public static final String SMC_MAX_VERSION_IOS = "smc.max.version.ios";

    /**
     * smc app版本号
     */
    public static final String SMC_MIN_VERSION_IOS = "smc.min.version.ios";

    /**
     * smc app下载路径
     */
    public static final String SMC_DOWNLOAD_PATH_IOS = "smc.download.path.ios";

    /**
     * smc加解密key
     */
    public static final String SMC_ENCRYPT_KEY = "smc.encrypt.key";

    /**
     * 代发货订单申请退款是否自动退
     */
    public static final String SHOP_ORDER_IS_AUTOMATIC_REFUND = "shop.order.isAutomatic.refund";

    /**
     * 自提出仓邮件主题
     */
    public static final String MAIL_SUBJECT_OF_STOCK_OUT = "mail.subject.of.stock.out";

    /**
     * 自提出仓邮件内容
     */
    public static final String MAIL_CONTENT_OF_STOCK_OUT = "mail.content.of.stock.out";
    /**
     * 自提订单取消邮件主题
     */
    public static final String MAIL_SUBJECT_OF_STOCK_CANCEL = "mail.subject.of.stock.cancel";

    /**
     * 自提订单取消邮件内容
     */
    public static final String MAIL_CONTENT_OF_STOCK_CANCEL = "mail.content.of.stock.cancel";

    /**
     * 邮件重发次数
     */
    public static final String MAIL_RESENDS_TIMES = "mail.resends.times";

    /**
     * fas配置
     */
    public static final String FAS_MERCHANT_NUMBER = "fas.merchant.number";
    public static final String FAS_SECRET_KEY = "fas.secret.key";
    public static final String FAS_VERIFICATION_BANK_URL = "fas.verification.bank.url";

    /**
     * 国内仓银行汇款凭证通知邮箱
     */
    public static final String DOMESTIC_BANK_REMITTANCE_EMAIL = "domestic.bank.remittance.email";

    /**
     * 海外仓银行汇款凭证通知邮箱
     */
    public static final String OVERSEAS_BANK_REMITTANCE_EMAIL = "overseas.bank.remittance.email";

    /**
     * 分销商申请通知邮箱
     */
    public static final String DISTRIBUTOR_APPLICATION_EMAIL = "distributor.application.email";

    /**
     * 退货申请通知邮箱
     */
    public static final String EMAIL_FOR_NOTIFICATION_OF_RETURN_APPLICATION = "email.for.notification.of.return.application";


    /**
     * 上传银行汇款凭证邮件主题
     */
    public static final String MAIL_SUBJECT_OF_BANK_REMITTANCE = "mail.subject.of.bank.remittance";

    /**
     * 上传银行汇款凭证邮件内容
     */
    public static final String MAIL_CONTENT_OF_BANK_REMITTANCE = "mail.content.of.bank.remittance";

    /**
     * 上传支票凭证邮件主题
     */
    public static final String MAIL_SUBJECT_OF_CHEQUE = "mail.subject.of.cheque";

    /**
     * 上传支票凭证邮件内容
     */
    public static final String MAIL_CONTENT_OF_CHEQUE = "mail.content.of.cheque";

    /**
     * 上传支票凭证邮件主题
     */
    public static final String MAIL_SUBJECT_OF_CASH = "mail.subject.of.cash";

    /**
     * 上传支票凭证邮件内容
     */
    public static final String MAIL_CONTENT_OF_CASH = "mail.content.of.cash";

    /**
     * 分销商申请邮件主题
     */
    public static final String MAIL_SUBJECT_OF_DISTRIBUTOR_APPLICATION = "mail.subject.of.distributor.application";

    /**
     * 分销商申请邮件内容
     */
    public static final String MAIL_CONTENT_OF_DISTRIBUTOR_APPLICATION = "mail.content.of.distributor.application";

    /**
     * 退货申请邮件主题
     */
    public static final String SUBJECT_OF_RETURN_REQUEST_EMAIL = "subject.of.return.request.email";

    /**
     * 退货申请邮件内容
     */
    public static final String RETURN_REQUEST_EMAIL_CONTENT = "return.request.email.content";

    /**
     * 隔N秒后可重打RFID标签
     */
    public static final String CAN_RETYPE_RFID_TIME = "can.retype.rfid.time";

    /**
     * 分销商提现申请通知邮箱
     */
    public static final String DISTRIBUTOR_WITHDRAW_EMAIL = "distributor.withdraw.email";

    /**
     * 分销商提现申请邮件主题
     */
    public static final String MAIL_SUBJECT_OF_DISTRIBUTOR_WITHDRAWAL_APPLICATION = "mail.subject.of.distributor.withdrawal.application";

    /**
     * 分销商提现申请邮件内容
     */
    public static final String MAIL_CONTENT_OF_DISTRIBUTOR_WITHDRAWAL_APPLICATION = "mail.content.of.distributor.withdrawal.application";

    /**
     * 支付完成发货通知邮件主题
     */
    public static final String MAIL_SUBJECT_OF_PAYMENT_COMPLETED_DELIVERY_NOTICE = "mail.subject.of.payment.completed.delivery.notice";

    /**
     * 支付完成发货通知邮件内容
     */
    public static final String MAIL_CONTENT_OF_PAYMENT_COMPLETED_DELIVERY_NOTICE = "mail.content.of.payment.completed.delivery.notice";

    /**
     * 支付完成发货通知邮件
     */
    public static final String PAYMENT_COMPLETED_DELIVERY_NOTICE_EMAIL = "payment.completed.delivery.notice.email";

    /**
     * 付款计划通知财务邮箱
     */
    public static final String EMAIL_FOR_NOTIFICATION_OF_FINANCE_APPLICATION = "email.for.notification.of.finance.application";

    /**
     * 采购付款通知主题
     */
    public static final String MAIL_SUBJECT_OF_PURCHASEPAYMENT_FINANCE = "mail.subject.of.purchasePayment.finance";


    /**
     * 采购付款通知内容
     */
    public static final String MAIL_CONTENT_OF_PURCHASEPAYMENT_FINANCE = "mail.content.of.purchasePayment.finance";

    /**
     * 采购付款提前几天通知
     */
    public static final String MAIL_NOTIFICATION_OF_PURCHASEPAYMENT_DAY = "mail.notification.of.purchasePayment.day";


    /*
      打印机参数配置
      医疗PET U9(树脂)标签
     */
//    public static final String PRINT_SETTING_PRINT_SPEED = "print.setting.print.speed";
//    public static final String PRINT_SETTING_PRINT_DARK_NESS = "print.setting.print.dark.ness";
//    public static final String PRINT_SETTING_PRINT_DPI = "print.setting.print.dpi";
//    public static final String LABEL_SETTING_LABEL_HEIGHT = "label.setting.label.height";
//    public static final String LABEL_SETTING_LABEL_WIDTH = "label.setting.label.width";
//    public static final String LABEL_SETTING_LABEL_GAP_HEIGHT = "label.setting.gap.height";
//    public static final String LABEL_SETTING_NAME_X = "label.setting.name.x";
//    public static final String LABEL_SETTING_NAME_Y = "label.setting.name.y";
//    public static final String LABEL_SETTING_CODE_X = "label.setting.code.x";
//    public static final String LABEL_SETTING_CODE_Y = "label.setting.code.y";
//    public static final String LABEL_SETTING_NAME_FONT_SIZE = "label.setting.name.font.size";
//    public static final String LABEL_SETTING_NAME_IS_MULTI_LINE = "label.setting.name.is.multi.line";
//    public static final String LABEL_SETTING_NAME_MAX_LENGTH = "label.setting.name.max.length";
//    public static final String LABEL_SETTING_CODE_SCALE = "label.setting.code.scale";
//    public static final String LABEL_SETTING_RFID_LOCK_PWD = "label.setting.rfid.lock.pwd";

    /*
      打印机参数配置
      不干胶 U9(树脂)标签
     */
//    public static final String PRINT_SETTING_PRINT_SPEED_STICKER = "print.setting.print.speed.sticker";
//    public static final String PRINT_SETTING_PRINT_DARK_NESS_STICKER = "print.setting.print.dark.ness.sticker";
//    public static final String PRINT_SETTING_PRINT_DPI_STICKER = "print.setting.print.dpi.sticker";
//    public static final String LABEL_SETTING_LABEL_HEIGHT_STICKER = "label.setting.label.height.sticker";
//    public static final String LABEL_SETTING_LABEL_WIDTH_STICKER = "label.setting.label.width.sticker";
//    public static final String LABEL_SETTING_LABEL_GAP_HEIGHT_STICKER = "label.setting.gap.height.sticker";
//    public static final String LABEL_SETTING_NAME_X_STICKER = "label.setting.name.x.sticker";
//    public static final String LABEL_SETTING_NAME_Y_STICKER = "label.setting.name.y.sticker";
//    public static final String LABEL_SETTING_CODE_X_STICKER = "label.setting.code.x.sticker";
//    public static final String LABEL_SETTING_CODE_Y_STICKER = "label.setting.code.y.sticker";
//    public static final String LABEL_SETTING_NAME_FONT_SIZE_STICKER = "label.setting.name.font.size.sticker";
//    public static final String LABEL_SETTING_NAME_IS_MULTI_LINE_STICKER = "label.setting.name.is.multi.line.sticker";
//    public static final String LABEL_SETTING_NAME_MAX_LENGTH_STICKER = "label.setting.name.max.length.sticker";
//    public static final String LABEL_SETTING_CODE_SCALE_STICKER = "label.setting.code.scale.sticker";
//    public static final String LABEL_SETTING_RFID_LOCK_PWD_STICKER = "label.setting.rfid.lock.pwd.sticker";

    /*
      打印机参数配置
      不干胶 R6p(树脂)标签
     */
//    public static final String PRINT_SETTING_PRINT_SPEED_STICKER_P6P = "print.setting.print.speed.sticker.r6p";
//    public static final String PRINT_SETTING_PRINT_DARK_NESS_STICKER_P6P = "print.setting.print.dark.ness.sticker.r6p";
//    public static final String PRINT_SETTING_PRINT_DPI_STICKER_P6P = "print.setting.print.dpi.sticker.r6p";
//    public static final String LABEL_SETTING_LABEL_HEIGHT_STICKER_P6P = "label.setting.label.height.sticker.r6p";
//    public static final String LABEL_SETTING_LABEL_WIDTH_STICKER_P6P = "label.setting.label.width.sticker.r6p";
//    public static final String LABEL_SETTING_LABEL_GAP_HEIGHT_STICKER_P6P = "label.setting.gap.height.sticker.r6p";
//    public static final String LABEL_SETTING_NAME_X_STICKER_P6P = "label.setting.name.x.sticker.r6p";
//    public static final String LABEL_SETTING_NAME_Y_STICKER_P6P = "label.setting.name.y.sticker.r6p";
//    public static final String LABEL_SETTING_CODE_X_STICKER_P6P = "label.setting.code.x.sticker.r6p";
//    public static final String LABEL_SETTING_CODE_Y_STICKER_P6P = "label.setting.code.y.sticker.r6p";
//    public static final String LABEL_SETTING_NAME_FONT_SIZE_STICKER_P6P = "label.setting.name.font.size.sticker.r6p";
//    public static final String LABEL_SETTING_NAME_IS_MULTI_LINE_STICKER_P6P = "label.setting.name.is.multi.line.sticker.r6p";
//    public static final String LABEL_SETTING_NAME_MAX_LENGTH_STICKER_P6P = "label.setting.name.max.length.sticker.r6p";
//    public static final String LABEL_SETTING_CODE_SCALE_STICKER_P6P = "label.setting.code.scale.sticker.r6p";
//    public static final String LABEL_SETTING_RFID_LOCK_PWD_STICKER_P6P = "label.setting.rfid.lock.pwd.sticker.r6p";

    /**
     * 打印机参数配置
     * 铜版纸 U9(蜡基)标签
     */
//    public static final String PRINT_SETTING_PRINT_SPEED_COPPER = "print.setting.print.speed.copper";
//    public static final String PRINT_SETTING_PRINT_DARK_NESS_COPPER = "print.setting.print.dark.ness.copper";
//    public static final String PRINT_SETTING_PRINT_DPI_COPPER = "print.setting.print.dpi.copper";
//    public static final String LABEL_SETTING_LABEL_HEIGHT_COPPER = "label.setting.label.height.copper";
//    public static final String LABEL_SETTING_LABEL_WIDTH_COPPER = "label.setting.label.width.copper";
//    public static final String LABEL_SETTING_LABEL_GAP_HEIGHT_COPPER = "label.setting.gap.height.copper";
//    public static final String LABEL_SETTING_NAME_X_COPPER = "label.setting.name.x.copper";
//    public static final String LABEL_SETTING_NAME_Y_COPPER = "label.setting.name.y.copper";
//    public static final String LABEL_SETTING_CODE_X_COPPER = "label.setting.code.x.copper";
//    public static final String LABEL_SETTING_CODE_Y_COPPER = "label.setting.code.y.copper";
//    public static final String LABEL_SETTING_NAME_FONT_SIZE_COPPER = "label.setting.name.font.size.copper";
//    public static final String LABEL_SETTING_NAME_IS_MULTI_LINE_COPPER = "label.setting.name.is.multi.line.copper";
//    public static final String LABEL_SETTING_NAME_MAX_LENGTH_COPPER = "label.setting.name.max.length.copper";
//    public static final String LABEL_SETTING_CODE_SCALE_COPPER = "label.setting.code.scale.copper";
//    public static final String LABEL_SETTING_RFID_LOCK_PWD_COPPER = "label.setting.rfid.lock.pwd.copper";

    //打印机总状态
    public static final String TOTAL_PRINTING_STATUS = "total.printing.status";

    //打印机暂停原因
    public static final String REASON_FOR_PRINTING_PAUSE = "reason.for.printing.pause";

    //线下销售及到店支付定时任务时间偏移量
    public static final String TIME_OFFSET = "time.offset";


    public final static String APP_NOFITY_SETTING = "app.notify.setting";
    public final static String APP_NOFITY_IS_SEND = "app.notify.is.send";
    public final static String APP_NOFITY_PRODUCT_ID = "app.nofity.project.id";
    public final static String APP_NOFITY_PASSWORD = "app.nofity.password";
    public final static String APP_NOFITY_URL1 = "app.nofity.url.1";
    public final static String APP_NOFITY_URL2 = "app.nofity.url.2";
    public final static String APP_NOFITY_MSG0 = "app.nofity.msg.0";
    public final static String APP_NOFITY_MSG1 = "app.nofity.msg.1";
    public final static String APP_NOFITY_MSG2 = "app.nofity.msg.2";
    public final static String APP_NOFITY_MSG3 = "app.nofity.msg.3";
    public final static String APP_NOFITY_MSG4 = "app.nofity.msg.4";
    public final static String APP_NOFITY_MSG5 = "app.nofity.msg.5";
    public final static String APP_NOFITY_MSG6 = "app.nofity.msg.6";

    public final static String ERP_CONFIG = "erp.config";
    //加盟商ID
    public final static String FRANCHISEE_WAREHOUSE_ID = "franchisee.warehouse.id";
}
