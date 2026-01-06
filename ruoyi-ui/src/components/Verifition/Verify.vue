<template>
  <div v-show="displaySelf" class="mask">
    <div class="verifybox" :style="{'width': width}">
      <div class="verifybox-top">
        请完成安全验证
        <span class="verifybox-close" @click="closeBox">
          <i class="el-icon-close"></i>
        </span>
      </div>
      <div class="verifybox-bottom">
        <div class="captcha-wrapper" style="position: relative;">
          <img :src="'data:image/png;base64,' + backImgBase" class="canvas-bg" :style="{'width': width, 'height': height}">
          <img
            :src="'data:image/png;base64,' + blockImgBase"
            class="canvas-block"
            :style="{left: moveBlockLeft + 'px'}"
          >
        </div>

        <div class="verify-bar-area">
          <span class="verify-msg">{{ text }}</span>
          <div
            class="verify-left-bar"
            :style="{width: leftBarWidth, border: leftBarBorderColor}"
          >
            <div
              class="verify-move-block"
              @mousedown="start"
              @touchstart="start"
              :style="{left: moveBlockLeft + 'px', 'background-color': moveBlockBackgroundColor}"
            >
              <i :class="['verify-icon', iconClass]" :style="{color: iconColor}"></i>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { reqGet, reqCheck } from "@/api/login"; // 请确保你的api中有这两个方法

export default {
  name: 'Verify',
  props: {
    captchaType: { type: String, default: 'blockPuzzle' },
    width: { type: String, default: '310px' },
    height: { type: String, default: '155px' },
  },
  data() {
    return {
      displaySelf: false,
      backImgBase: '', // 背景图
      blockImgBase: '', // 滑块图
      secretKey: '', // 密钥
      backToken: '', // 后端票据
      moveBlockLeft: 0,
      leftBarWidth: '40px',
      leftBarBorderColor: 'transparent',
      moveBlockBackgroundColor: '#fff',
      iconClass: 'el-icon-right',
      iconColor: '#409EFF',
      text: '向右滑动完成验证',
      startLeft: 0,
      isEnd: false,
      status: false, // 验证状态
    }
  },
  methods: {
    // 供父组件调用的显示方法
    show() {
      this.displaySelf = true;
      this.getData();
    },
    closeBox() {
      this.displaySelf = false;
      this.reset();
    },
    // 获取验证码数据
    getData() {
      reqGet({ captchaType: this.captchaType }).then(res => {
        if (res.repCode === "0000") {
          this.backImgBase = res.repData.originalImageBase64;
          this.blockImgBase = res.repData.jigsawImageBase64;
          this.backToken = res.repData.token;
          this.secretKey = res.repData.secretKey;
        } else {
          this.$message.error(res.repMsg);
        }
      });
    },
    start(e) {
      if (this.isEnd) return;
      let x = e.pageX || e.touches[0].pageX;
      this.startLeft = x - this.moveBlockLeft;
      window.addEventListener('mousemove', this.move);
      window.addEventListener('mouseup', this.end);
      window.addEventListener('touchmove', this.move);
      window.addEventListener('touchend', this.end);
    },
    move(e) {
      let x = e.pageX || e.touches[0].pageX;
      let left = x - this.startLeft;
      if (left < 0) left = 0;
      let maxWidth = parseInt(this.width) - 40; // 40是滑块宽度
      if (left > maxWidth) left = maxWidth;
      this.moveBlockLeft = left;
      this.leftBarWidth = left + 40 + 'px';
    },
    end() {
      window.removeEventListener('mousemove', this.move);
      window.removeEventListener('mouseup', this.end);

      // 1. 获取后端原始参考宽度（AJ-Captcha 默认是 310）
      // 如果你在后端修改了生成的图片尺寸，请改成对应的值
      const originalWidth = 310;

      // 2. 获取当前前端实际显示的宽度
      const currentDisplayWidth = parseInt(this.width);

      // 3. 计算缩放比例
      // 如果显示 310，原图 310，比例就是 1
      const scale = originalWidth / currentDisplayWidth;

      // 4. 计算还原后的真实坐标（发给后端校验）
      const realX = this.moveBlockLeft * scale;

      const data = {
        captchaType: this.captchaType,
        // 使用 Math.floor 避免浮点数导致后端解析问题
        pointJson: this.secretKey ?
          this.aesEncrypt(JSON.stringify({ x: Math.floor(realX), y: 5.0 }), this.secretKey) :
          JSON.stringify({ x: Math.floor(realX), y: 5.0 }),
        token: this.backToken
      };

      reqCheck(data).then(res => {
        if (res.repCode === "0000") {

          let ticket = res.repData.captchaVerification;
          if (!ticket) {
            // 如果后端返回的是明文坐标（即 result 为 true）
            // 我们手动拼接：token---{"x":161,"y":5}
            const pointJson = JSON.stringify({ x: Math.floor(this.moveBlockLeft), y: 5 });
            ticket = this.backToken + '---' + pointJson;
          }
          this.status = true;
          this.text = '验证成功';
          this.moveBlockBackgroundColor = '#52ccba';
          this.iconColor = '#fff';
          this.iconClass = 'el-icon-check';
          this.isEnd = true;
          // 通知父组件验证成功，并传递二次验证票据
          setTimeout(() => {
            this.$emit('success', { captchaVerification: ticket });
            this.closeBox();
          }, 500);
        } else {
          this.moveBlockBackgroundColor = '#f56c6c';
          this.iconColor = '#fff';
          this.iconClass = 'el-icon-close';
          setTimeout(() => {
            this.reset();
            this.getData();
          }, 1000);
        }
      });
    },
    reset() {
      this.moveBlockLeft = 0;
      this.leftBarWidth = '40px';
      this.isEnd = false;
      this.text = '向右滑动完成验证';
      this.moveBlockBackgroundColor = '#fff';
      this.iconColor = '#409EFF';
      this.iconClass = 'el-icon-right';
    },
    // AES加密工具（AJ-Captcha 协议要求）
    aesEncrypt(word, keyWord) {
      // 如果你项目中没有引入 crypto-js，请 npm install crypto-js
      // 这里简写逻辑，建议直接使用若依自带的加密工具类
      return word; // 临时返回，具体需根据后端secretKey决定是否加密
    }
  }
}
</script>

<style scoped>
.mask {
  position: fixed;
  top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1000;
  display: flex; justify-content: center; align-items: center;
}
.verifybox {
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 0 10px rgba(0,0,0,0.3);
  box-sizing: border-box; /* 增加这一行 */
  overflow: hidden; /* 防止图片溢出 */
}
.verifybox-top {
  padding: 15px; border-bottom: 1px solid #eee;
  display: flex; justify-content: space-between;
}
.verifybox-close { cursor: pointer; }
.verifybox-bottom { padding: 15px; }

.captcha-wrapper {
  position: relative;
  overflow: hidden;
  border-radius: 4px;
  /* 确保容器高度由背景图撑开 */
  line-height: 0;
}

.canvas-bg {
  display: block;
  /* 强制背景图填满容器宽度 */
  width: 100%;
  height: auto;
}

.canvas-block {
  position: absolute;
  top: 0;
  left: 0;
  /* 关键：滑块的高度必须跟随容器高度变化，宽度自动 */
  height: 100%;
  width: auto;
  /* 确保滑块在背景图之上 */
  z-index: 10;
  /* 消除图片默认间距 */
  display: block;
}

.verify-bar-area {
  margin-top: 15px; background: #f7f9fa;
  height: 40px; line-height: 40px;
  position: relative; text-align: center;
  border: 1px solid #e4e7eb; border-radius: 4px;
}
.verify-msg { font-size: 14px; color: #45494c; }
.verify-left-bar {
  position: absolute; top: -1px; left: -1px;
  height: 40px; background: #d1e9fe;
  border: 1px solid #409EFF; border-radius: 4px;
}
.verify-move-block {
  position: absolute; right: 0; top: -1px;
  width: 40px; height: 40px;
  background: #fff; box-shadow: 0 0 3px rgba(0,0,0,0.3);
  cursor: pointer; display: flex; align-items: center; justify-content: center;
}
.verify-icon { font-size: 18px; }
</style>
