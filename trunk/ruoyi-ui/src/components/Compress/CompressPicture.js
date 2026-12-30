import Compressor from 'compressorjs'

/**
 * 图片压缩
 *
 * @param image 图片文件
 * @param backType  图片文件类型
 * @param quality 压缩比率
 *
 * @returns 压缩完成后的图片
 */
export function compressPicture(image, backType, quality) {
  console.log('开始压缩 压缩比：' + quality)
  return new Promise((resolve, reject) => {
    new Compressor(image, {
      quality: quality || 0.8,
      success(result) {
        let file = new File([result], image.name, { type: image.type })
        if (!backType || backType === 'blob') {
          console.log('压缩完成 blob')
          resolve(result)
        } else if (backType === 'file') {
          console.log('压缩完成 file')
          resolve(file)
        } else {
          console.log('压缩完成')
          resolve(file)
        }
      },
      error(err) {
        console.log('图片压缩失败', err)
        reject(err)
      }
    })
  })
}
