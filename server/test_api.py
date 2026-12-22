import os,tempfile
from unittest.mock import patch
from fastapi.testclient import TestClient
with tempfile.TemporaryDirectory() as d:
 os.environ.update(KAVENEGAR_KEY="fake",KAVENEGAR_TEMPLATE="test",LOCAL_MODELS="qwen2.5:3b",LOCAL_CHAT_URL="http://127.0.0.1:11434/v1/chat/completions",DB_PATH=d+'/test.db')
 import main
 c=TestClient(main.app)
 p={'phone':'09123456789'}
 q={'messages':[{'role':'user','content':'Hi'}],'model':'qwen2.5:3b'}
 assert c.post('/chat',json=q).status_code==401
 with patch.object(main,'deliver',return_value=True) as sms:
  assert c.post('/send',json=p).status_code==200
  assert c.post('/send',json=p).status_code==429
  code=sms.call_args.args[1]
  assert c.post('/verify',json={**p,'code':'oops'}).status_code==401
  token=c.post('/verify',json={**p,'code':code}).json()['token']
  assert c.post('/verify',json={**p,'code':code}).status_code==401
 h={'Authorization':'Bearer '+token}
 assert c.post('/chat',headers=h,json={**q,'model':'other'}).status_code==400
 with patch.object(main.httpx,'post',return_value=main.httpx.Response(200,json={'ok':True})) as provider:
  assert c.post('/chat',headers=h,json=q).json()['ok']
  assert provider.call_args.args[0].startswith("http://127.0.0.1:")
  assert provider.call_args.kwargs['json']['model']=='qwen2.5:3b'
 print('9 server checks passed, mocked SMS and completion')
