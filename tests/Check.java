package ai.fereshteh;
public class Check {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError(n);}
 public static void main(String[] args){
 for(int t=0;t<3;t++){
 Lesson l=new Lesson(t);l.reply("سلام");check(l.stage==1);l.reply("evening");check(l.stage==2);
 for(int i=0;i<3;i++){l.reply(l.row()[2]);check(l.scores[i]==2);l.advance();}
 check(l.done);
 Lesson r=new Lesson(t);r.startReview(1);r.reply("help");check(r.repeat);r.reply(r.row()[2]);check(r.scores[1]==1);r.advance();check(r.done&&r.scores[0]==-1);
 }
 Lesson a=new Lesson(0);a.reply("hi");a.reply("help");check(a.repeat);a.reply("صبح");a.reply("Give me discount");check(a.p.contains("discount")&&a.scores[0]==1);a.advance();a.reply("help");a.reply("help");check(a.scores[1]==0);
 check(Lesson.interval(0)==86400000L);check(Lesson.interval(6)==32*86400000L);
 System.out.println("Passed "+n+" checks");}
}
