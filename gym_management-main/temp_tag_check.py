from pathlib import Path
from html.parser import HTMLParser
path = Path('src/app/pages/subscription/subscription.component.html')
text = path.read_text(encoding='utf-8')
class TagParser(HTMLParser):
    def __init__(self):
        super().__init__()
        self.stack=[]
        self.errors=[]
    def handle_starttag(self, tag, attrs):
        if tag in ['br','img','input','meta','link','hr','area','base','col','embed','param','source','track','wbr']:
            return
        self.stack.append((tag,self.getpos()))
    def handle_endtag(self, tag):
        if not self.stack:
            self.errors.append(('unmatched_close', tag, self.getpos()))
            return
        last,pos=self.stack.pop()
        if last!=tag:
            self.errors.append(('mismatch', last, tag, pos, self.getpos(), [(t,p) for t,p in self.stack[-10:]]))
parser = TagParser()
parser.feed(text)
print('errors', len(parser.errors))
for e in parser.errors[:20]:
    print(e)
print('remaining', len(parser.stack))
for item in parser.stack[-20:]:
    print('leftover', item)
