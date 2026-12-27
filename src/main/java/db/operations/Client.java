package db.operations;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.nio.client.HttpAsyncClientBuilder;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestClientBuilder.HttpClientConfigCallback;
import org.json.JSONObject;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.indices.DeleteIndexRequest;
import co.elastic.clients.elasticsearch.indices.ElasticsearchIndicesClient;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import co.elastic.clients.util.BinaryData;
import main.Main;

public class Client {

	private ElasticsearchClient client = null;
	private RestClient restClient = null;
	
	public Client() {
	}
	
	public Response refresh(String nameIndex) {
		Request request = new Request(
		    "POST",  
		    "/"+nameIndex+"/_refresh");
		
		Response response = null;
		try {
			response = restClient.performRequest(request);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return response;
	}
	
	public Response searchQuery(String nameIndex, String query, int hits) {
		Request request = new Request(
		    "GET",  
		    "/"+nameIndex+"/_search"+((hits>=0) ? "?size="+hits : ""));
		//
		return query(request, query);
	}
	
	public Response deleteQuery(String nameIndex, String query) {
		Request request = new Request(
		    "POST",  
		    "/"+nameIndex+"/_delete_by_query");
		//
		return query(request, query);
	}
	
	public Response updateQuery(String nameIndex, String query) {
		Request request = new Request(
		    "POST",  
		    "/"+nameIndex+"/_update_by_query");
		//
		return query(request, query);
	}
	
	public Response query(Request request, String query) {
		request.setEntity(new StringEntity(query, ContentType.APPLICATION_JSON));
		
		Response response = null;
		try {
			response = restClient.performRequest(request);
		} catch (IOException e) {
			e.printStackTrace();
		}
		//
		return response;
	}
	
	public IndexResponse indexDocJson(String nameIndex, JSONObject jo) {
		Reader input = new StringReader(
				Main.operations.encodingUTF8(jo.toString()));
		
		IndexRequest<JsonData> request = IndexRequest.of(i -> i
		    .index(nameIndex)
		    .withJson(input)
		);

		IndexResponse response = null;
		try {
			response = client.index(request);
		} catch (ElasticsearchException | IOException e) {
			e.printStackTrace();
			System.exit(0);
		}
		
		return response;
	}
	
	public BulkResponse indexBulkJson(String nameIndex, List<JSONObject> documents) {
		if(documents.size() > 0) {
			BulkRequest.Builder br = new BulkRequest.Builder();
			//
			for (JSONObject jo : documents) {
				// Convert JSONObject to byte array
				byte[] jsonBytes = jo.toString().getBytes(StandardCharsets.UTF_8);
				// Create BinaryData object with byte array and content type
				BinaryData data = BinaryData.of(jsonBytes, ContentType.APPLICATION_JSON.toString());
				//
			    br.operations(op -> op           
			        .index(idx -> idx            
			            .index(nameIndex)      
			            .document(data)
			        )
			    );
			}
			//
			BulkResponse result = null;
			try {
				result = client.bulk(br.build());
			} catch (ElasticsearchException | IOException e) {
				e.printStackTrace();
				System.exit(0);
			}
			//
			return result;
		}
		return null;
	}

	
	public void createClient(String user, String pwd) {
		final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
		credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(user, pwd));

		RestClientBuilder builder = RestClient.builder(
	    new HttpHost("localhost", 9200))
	    .setHttpClientConfigCallback(new HttpClientConfigCallback() {
	        @Override
	        public HttpAsyncClientBuilder customizeHttpClient(
	                HttpAsyncClientBuilder httpClientBuilder) {
	            return httpClientBuilder
	                .setDefaultCredentialsProvider(credentialsProvider);
	        }
	    });
		
		
		restClient = builder.build();
		
		ElasticsearchTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper());

		client = new ElasticsearchClient(transport);
	}
	
	public void deleteIndex(String nameIndex) {
		ElasticsearchIndicesClient indices = client.indices();

		DeleteIndexRequest.Builder deleteIndexBuilder = new DeleteIndexRequest.Builder(); 
		deleteIndexBuilder.index(nameIndex);

		DeleteIndexRequest deleteIndexRequest = deleteIndexBuilder.build();

		try {
			indices.delete(deleteIndexRequest);
		} catch (ElasticsearchException | IOException e) {
			e.printStackTrace();
		}
	}
	
	public void createIndex(String nameIndex, String body) {
		Request request = new Request(
		    "PUT",  
		    "/"+nameIndex);
		
		request.setEntity(new StringEntity(body, ContentType.APPLICATION_JSON));
		
		try {
			restClient.performRequest(request);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public ElasticsearchClient getClient() {
		return client;
	}
	
}
