package enterprise.sharma.prateek.cachesphere.dto;

public record ApiResponse<T> (

		boolean success, String cacheLevel, double executionTimeMs, String message, T data

) {

}
