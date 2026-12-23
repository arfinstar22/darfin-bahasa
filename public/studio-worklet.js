class DarfinRecorder extends AudioWorkletProcessor{
 constructor(){super();this.buf=new Float32Array(2048);this.i=0;this.active=true;this.port.onmessage=e=>{if(e.data==='stop'){this.active=false;this.flush();this.port.postMessage('done')}}}
 flush(){if(this.i){const data=this.buf.slice(0,this.i);this.port.postMessage(data,[data.buffer]);this.i=0}}
 process(inputs){if(!this.active)return true;const data=inputs[0]?.[0];if(!data)return true;for(const v of data){this.buf[this.i++]=v;if(this.i===this.buf.length)this.flush()}return true}
}
registerProcessor('dl-recorder',DarfinRecorder);
