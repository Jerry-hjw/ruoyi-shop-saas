import { getImgUrl } from "@/api/api"

export default function getImg(imgPath) {
  return imgPath?getImgUrl() + imgPath:null;
}
