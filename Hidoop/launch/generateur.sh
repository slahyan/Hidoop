cd "../src/"
cp "filesample.txt" "/work/data.txt"
cd "/work/"
for ((n=0;n<$1;n++));do
	cat data.txt data.txt > temp
	mv temp data.txt
done
