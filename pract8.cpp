#include<iostream>
#include<vector>
#include<queue>
#include<utility>
#include<algorithm>
#include<climits>
#include<functional>
using namespace std;


void djikstra(int source,vector<vector<pair<int,int>>>& graph,int n){
    vector<int> dist(n,INT_MAX);
    vector<int> parent(n,-1);

    priority_queue<pair<int,int>,vector<pair<int,int>>,
    greater<pair<int,int>>
    >pq;

    dist[source]=0;
    pq.push({0,source});

    while(!pq.empty()){
        int cost = pq.top().first;
        int u = pq.top().second;
        pq.pop();

        if(cost>dist[u])
            continue;

        for(auto edge : graph[u]){
            int v = edge.first;
            int weight=edge.second;

            if(dist[u]+weight<dist[v]){
                dist[v]=dist[u]+weight;
                parent[v]=u;

                pq.push({dist[v],v});
            }
        }
    }
    cout<<"\nShortest paths from Router "<<source<<":\n";

    for(int i=0;i<n;i++){
        cout<<"Router "<< i << ": Cost =";
        
        if(dist[i]==INT_MAX){
            cout<<"Unreachable\n";
            continue;

        }

        cout<<dist[i]<<", Path = ";

        vector<int> path;

        for(int v=i;v != -1 ; v=parent[v])  
            path.push_back(v);

        reverse(path.begin(),path.end());

        for(int v: path)    
            cout<< v <<" ";
        
        cout<<"\n";
    }

}

int main(){
    int n,m;

    cout<<"Enter number of routers and links";
    cin>>n>>m;

    vector<vector<pair<int,int>>> graph(n);

    cout<<"Enter links (router1 router2 cost):\n";

    for(int i=0;i<m;i++){
        int u,v,w;
        cin>>u >> v >> w;

        graph[u].push_back({v,w});
        graph[v].push_back({u,w});

    }
    int source;

    cout<<"Enter source router: ";
    cin>>source;

    djikstra(source,graph,n);

    return 0;
}