import CryptoJS from 'crypto-js'

// 加密密钥（实际项目中应该从环境变量读取）
const SECRET_KEY = 'zhfk_secret_key_2026'

/**
 * 加密方法 - 使用与Java兼容的方式
 * 直接使用密钥而不是EVP_BytesToKey派生
 */
export const encrypt = (data: string): string => {
  // 将密钥转换为WordArray
  const key = CryptoJS.enc.Utf8.parse(SECRET_KEY)
  // 使用ECB模式（与Java默认一致）
  const encrypted = CryptoJS.AES.encrypt(data, key, {
    mode: CryptoJS.mode.ECB,
    padding: CryptoJS.pad.Pkcs7
  })
  return encrypted.toString()
}

/**
 * 解密方法
 */
export const decrypt = (encryptedData: string): string => {
  const key = CryptoJS.enc.Utf8.parse(SECRET_KEY)
  const decrypted = CryptoJS.AES.decrypt(encryptedData, key, {
    mode: CryptoJS.mode.ECB,
    padding: CryptoJS.pad.Pkcs7
  })
  return decrypted.toString(CryptoJS.enc.Utf8)
}
