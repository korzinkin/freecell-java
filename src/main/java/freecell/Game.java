package freecell;
import java.util.*;
import java.util.stream.*;

public final class Game {

    public record Move(int from, int to, int count) {

        private void execute(Game game) {
            game.transfer(this);
        }

        private void reverse(Game game) {
            game.transfer(new Move(to, from, count));
        }
    }

    public static int rank(int c){return c%13+1;}

    public static int suit(int c){return c/13;}

    public static boolean red(int c){return suit(c)%2==1;}

    public static boolean fits(int c,int below){return rank(c)+1==rank(below)&&red(c)!=red(below);}
    final long seed;
    final List<List<Integer>> piles=new ArrayList<>();
    final List<Move> journal=new ArrayList<>();
    final Deque<Move> redo=new ArrayDeque<>();

    public Game(long seed){this.seed=seed; reset();}
    private void reset(){piles.clear(); for(int i=0;i<16;i++)piles.add(new ArrayList<>()); var deck=IntStream.range(0,52).boxed().collect(Collectors.toCollection(ArrayList::new)); Collections.shuffle(deck,new Random(seed)); for(int i=0;i<52;i++)piles.get(i%8).add(deck.get(i));}

    public List<List<Integer>> state(){return piles.stream().map(List::copyOf).toList();}

    public int capacity(int destination){int cells=0,cols=0;for(int i=8;i<12;i++)if(piles.get(i).isEmpty())cells++;for(int i=0;i<8;i++)if(i!=destination&&piles.get(i).isEmpty())cols++;return (cells+1)*(1<<cols);}

    public boolean legal(Move m){int a=m.from(),b=m.to(),n=m.count();if(a<0||a>=12||b<0||b>=16||a==b||n<1)return false;var s=piles.get(a);var d=piles.get(b);if(n>s.size()||(a>=8&&n!=1))return false;int k=s.size()-n,c=s.get(k);for(int i=k+1;i<s.size();i++)if(!fits(s.get(i),s.get(i-1)))return false;if(b>=12)return n==1&&suit(c)==b-12&&rank(c)==d.size()+1;if(b>=8)return n==1&&d.isEmpty();return n<=capacity(b)&&(d.isEmpty()||fits(c,d.get(d.size()-1)));}
    private void transfer(Move m){var s=piles.get(m.from());var tail=s.subList(s.size()-m.count(),s.size());piles.get(m.to()).addAll(tail);tail.clear();}

    public Move play(Move m) {
        if (!legal(m)) {
            throw new IllegalArgumentException("Illegal move: " + m);
        }

        m.execute(this);
        journal.add(m);
        redo.clear();

        return m;
    }


    public boolean undo() {
        if (journal.isEmpty()) {
            return false;
        }

        Move m = journal.remove(journal.size() - 1);
        m.reverse(this);
        redo.push(m);

        return true;
    }


    public boolean redo() {
        if (redo.isEmpty()) {
            return false;
        }

        Move m = redo.pop();
        m.execute(this);
        journal.add(m);

        return true;
    }
    public List<Move> moves(){var out=new ArrayList<Move>();for(int a=0;a<12;a++)for(int b=0;b<16;b++)for(int n=1;n<=piles.get(a).size();n++){var m=new Move(a,b,n);if(legal(m))out.add(m);}return out;}

    public List<Move> auto(){var out=new ArrayList<Move>();while(true){var m=moves().stream().filter(x->x.to()>=12).filter(x->{int c=piles.get(x.from()).get(piles.get(x.from()).size()-1);return rank(c)<=2||IntStream.range(0,4).filter(s->s%2!=suit(c)%2).allMatch(s->piles.get(12+s).size()>=rank(c)-1);}).findFirst();if(m.isEmpty())return out;out.add(play(m.get()));}}

    public boolean won(){return piles.subList(12,16).stream().mapToInt(List::size).sum()==52;}

    public boolean stuck(){return !won()&&moves().isEmpty();}

    public String key(){return piles.subList(0,8).stream().map(Object::toString).sorted().toList()+"|"+piles.subList(8,12).stream().map(Object::toString).sorted().toList()+"|"+piles.subList(12,16);}
}
